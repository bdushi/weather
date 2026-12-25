package al.bruno.subscription.data.store

import al.bruno.subscription.domain.model.PurchaseResult
import al.bruno.subscription.domain.model.SubscriptionOffer
import al.bruno.subscription.domain.model.SubscriptionPeriod
import android.content.Context
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClient.BillingResponseCode
import com.android.billingclient.api.BillingClient.ProductType
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingFlowParams.ProductDetailsParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.android.billingclient.api.queryProductDetails
import com.android.billingclient.api.queryPurchasesAsync
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Google Play. The product has one plan for each [SubscriptionPeriod], told apart by how often it is paid.
 *
 * Only connects when something is asked, so an app that sells nothing never does.
 *
 * @property connection The last try to connect. Goes on when whoever asked stops waiting, as Google Play refuses a second one
 * next to it.
 * @property opened Gets the result of the purchase that is open, as Google Play tells it to a listener of the client.
 */
internal class GooglePlayStore(
    context: Context,
    private val product: String,
    private val activity: CurrentActivity,
) : StoreDataSource {

    private var opened: CompletableDeferred<PurchaseResult>? = null

    private val client = BillingClient.newBuilder(context)
        .setListener { result, purchases -> opened?.complete(result.toPurchaseResult(purchases.orEmpty())) }
        .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
        .enableAutoServiceReconnection()
        .build()

    private val connecting = Mutex()
    private var connection: CompletableDeferred<BillingResult>? = null

    override suspend fun purchase(): StorePurchase? {
        connect()
        val parameters = QueryPurchasesParams.newBuilder().setProductType(ProductType.SUBS).build()
        val answer = client.queryPurchasesAsync(parameters)
        answer.billingResult.check()
        return answer.purchasesList
            .firstOrNull { it.purchaseState == Purchase.PurchaseState.PURCHASED && it.productsList.any { bought -> bought.productId == product } }
            ?.let { StorePurchase(it.purchaseToken, it.isAcknowledged) }
    }

    override suspend fun offers(): List<SubscriptionOffer> =
        plans(details()).map { (period, plan) -> SubscriptionOffer(period, plan.price.formattedPrice) }

    override suspend fun buy(period: SubscriptionPeriod): PurchaseResult = withContext(Dispatchers.Main.immediate) {
        val details = details()
        val plan = plans(details)[period]
        val shownAbove = activity.value
        if (details == null || plan == null || shownAbove == null) return@withContext PurchaseResult.FAILED
        val chosen = ProductDetailsParams.newBuilder().setProductDetails(details).setOfferToken(plan.offerToken).build()
        val result = CompletableDeferred<PurchaseResult>().also { opened = it }
        val launched = client.launchBillingFlow(shownAbove, BillingFlowParams.newBuilder().setProductDetailsParamsList(listOf(chosen)).build())
        if (launched.responseCode == BillingResponseCode.OK) result.await() else launched.toPurchaseResult(emptyList())
    }

    private suspend fun details(): ProductDetails? {
        connect()
        val subscription = QueryProductDetailsParams.Product.newBuilder().setProductId(product).setProductType(ProductType.SUBS).build()
        val answer = client.queryProductDetails(QueryProductDetailsParams.newBuilder().setProductList(listOf(subscription)).build())
        answer.billingResult.check()
        return answer.productDetailsList?.firstOrNull()
    }

    private fun plans(details: ProductDetails?): Map<SubscriptionPeriod, ProductDetails.SubscriptionOfferDetails> {
        val plans = details?.subscriptionOfferDetails.orEmpty().filter { it.offerId == null }
        return SubscriptionPeriod.entries.mapNotNull { period ->
            plans.firstOrNull { it.price.billingPeriod == period.code }?.let { period to it }
        }.toMap()
    }

    private suspend fun connect() = connecting.withLock {
        if (client.isReady) return@withLock
        val connected = connection?.takeIf { it.isActive } ?: startConnection()
        connected.await().check()
    }

    private fun startConnection() = CompletableDeferred<BillingResult>().also { connected ->
        connection = connected
        client.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                connected.complete(result)
            }

            override fun onBillingServiceDisconnected() = Unit
        })
    }

    private fun BillingResult.check() = check(responseCode == BillingResponseCode.OK) { "Google Play: $responseCode" }

    private fun BillingResult.toPurchaseResult(purchases: List<Purchase>) = when (responseCode) {
        BillingResponseCode.OK ->
            if (purchases.any { it.purchaseState == Purchase.PurchaseState.PENDING }) PurchaseResult.PENDING else PurchaseResult.BOUGHT
        BillingResponseCode.ITEM_ALREADY_OWNED -> PurchaseResult.BOUGHT
        BillingResponseCode.USER_CANCELED -> PurchaseResult.CANCELED
        else -> PurchaseResult.FAILED
    }

    private val ProductDetails.SubscriptionOfferDetails.price get() = pricingPhases.pricingPhaseList.last()

    private val SubscriptionPeriod.code get() = when (this) {
        SubscriptionPeriod.MONTH -> "P1M"
        SubscriptionPeriod.YEAR -> "P1Y"
    }
}
