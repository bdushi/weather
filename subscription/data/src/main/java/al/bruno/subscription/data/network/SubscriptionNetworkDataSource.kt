package al.bruno.subscription.data.network

/** Tells the server about a purchase. It confirms it to the store, which gives the money back otherwise. */
internal fun interface SubscriptionNetworkDataSource {
    suspend fun confirm(token: String): Boolean
}
