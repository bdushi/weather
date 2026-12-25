package al.bruno.subscription.data.store

import al.bruno.subscription.domain.model.PurchaseResult
import al.bruno.subscription.domain.model.SubscriptionOffer
import al.bruno.subscription.domain.model.SubscriptionPeriod
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay

internal fun testStore(): StoreDataSource = TestStore()

/** Sells for no money, until the app is closed. Only a server that knows [TOKEN] gives more questions for it. */
private class TestStore : StoreDataSource {
    private var bought: StorePurchase? = null

    override suspend fun purchase(): StorePurchase? = bought

    override suspend fun offers(): List<SubscriptionOffer> =
        listOf(SubscriptionOffer(SubscriptionPeriod.MONTH, "€0.99"), SubscriptionOffer(SubscriptionPeriod.YEAR, "€9.99"))

    override suspend fun buy(period: SubscriptionPeriod): PurchaseResult {
        delay(1.seconds)
        bought = StorePurchase(TOKEN, isConfirmed = false)
        return PurchaseResult.BOUGHT
    }

    private companion object {
        const val TOKEN = "test-store-subscription"
    }
}
