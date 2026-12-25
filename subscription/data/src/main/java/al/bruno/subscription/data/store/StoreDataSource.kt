package al.bruno.subscription.data.store

import al.bruno.subscription.domain.model.PurchaseResult
import al.bruno.subscription.domain.model.SubscriptionOffer
import al.bruno.subscription.domain.model.SubscriptionPeriod

/**
 * - [purchase]: The subscription of the user of the store, or null. Fails when the store can't be reached.
 * - [offers]: Empty when nothing is sold here.
 */
internal interface StoreDataSource {
    suspend fun purchase(): StorePurchase?

    suspend fun offers(): List<SubscriptionOffer>

    suspend fun buy(period: SubscriptionPeriod): PurchaseResult
}

/** @property isConfirmed Whether the server has already told the store that it knows about it. */
internal data class StorePurchase(val token: String, val isConfirmed: Boolean)

/** For a build that sells nothing. */
internal object ClosedStore : StoreDataSource {
    override suspend fun purchase(): StorePurchase? = null
    override suspend fun offers(): List<SubscriptionOffer> = emptyList()
    override suspend fun buy(period: SubscriptionPeriod): PurchaseResult = PurchaseResult.FAILED
}
