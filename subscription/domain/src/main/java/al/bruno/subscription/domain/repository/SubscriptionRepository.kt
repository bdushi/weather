package al.bruno.subscription.domain.repository

import al.bruno.subscription.domain.model.PurchaseResult
import al.bruno.subscription.domain.model.Subscription
import al.bruno.subscription.domain.model.SubscriptionPeriod
import kotlinx.coroutines.flow.StateFlow

/**
 * - [refresh]: Asks the store again. Finds what was bought on another phone with the same store account. Never fails.
 * - [buy]: Opens the store, and returns when the user is done there.
 */
interface SubscriptionRepository {
    val subscription: StateFlow<Subscription>

    suspend fun refresh()

    suspend fun buy(period: SubscriptionPeriod): PurchaseResult
}
