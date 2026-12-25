package al.bruno.subscription.data.repository

import al.bruno.subscription.data.network.SubscriptionNetworkDataSource
import al.bruno.subscription.data.store.StoreDataSource
import al.bruno.subscription.domain.model.PurchaseResult
import al.bruno.subscription.domain.model.Subscription
import al.bruno.subscription.domain.model.SubscriptionPeriod
import al.bruno.subscription.domain.repository.SubscriptionRepository
import al.bruno.weather.core.common.orElse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.koin.core.annotation.Single

/**
 * The store says what was bought, and the server decides what it is worth. While the store can't be reached, the last
 * answer stays. A purchase the server didn't hear about is sent again at every refresh. Only one refresh runs at a time,
 * so that a slow answer from before a purchase can't replace the purchase.
 */
@Single(createdAtStart = false, binds = [SubscriptionRepository::class])
internal class SubscriptionRepositoryImpl(
    private val store: StoreDataSource,
    private val server: SubscriptionNetworkDataSource,
) : SubscriptionRepository {

    private val _subscription = MutableStateFlow<Subscription>(Subscription.Loading)
    override val subscription: StateFlow<Subscription> = _subscription.asStateFlow()

    private val refreshing = Mutex()

    override suspend fun refresh() = refreshing.withLock {
        val known = _subscription.value.takeIf { it != Subscription.Loading } ?: Subscription.Unavailable
        _subscription.value = orElse(known) { load() }
    }

    override suspend fun buy(period: SubscriptionPeriod): PurchaseResult {
        val result = orElse(PurchaseResult.FAILED) { store.buy(period) }
        if (result == PurchaseResult.BOUGHT) refresh()
        return result
    }

    private suspend fun load(): Subscription {
        val purchase = store.purchase()
        if (purchase != null) {
            if (!purchase.isConfirmed) orElse(false) { server.confirm(purchase.token) }
            return Subscription.Active(purchase.token)
        }
        val offers = store.offers()
        return if (offers.isEmpty()) Subscription.Unavailable else Subscription.Offered(offers)
    }
}
