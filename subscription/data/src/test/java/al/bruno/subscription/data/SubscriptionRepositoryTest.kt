package al.bruno.subscription.data

import al.bruno.subscription.data.di.subscriptionServer
import al.bruno.subscription.data.network.SubscriptionDataSource
import al.bruno.subscription.data.repository.SubscriptionRepositoryImpl
import al.bruno.subscription.data.store.StoreDataSource
import al.bruno.subscription.data.store.StorePurchase
import al.bruno.subscription.domain.model.PurchaseResult
import al.bruno.subscription.domain.model.Subscription
import al.bruno.subscription.domain.model.SubscriptionOffer
import al.bruno.subscription.domain.model.SubscriptionPeriod
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SubscriptionRepositoryTest {

    private val monthly = SubscriptionOffer(SubscriptionPeriod.MONTH, "€0.99")
    private val sent = mutableListOf<Pair<String, String>>()

    private class Store(var bought: StorePurchase? = null, var offers: List<SubscriptionOffer>, var result: PurchaseResult) : StoreDataSource {
        var isOffline = false
        var beforeOffers: suspend () -> Unit = {}
        override suspend fun purchase() = if (isOffline) error("offline") else bought
        override suspend fun offers() = offers.also { beforeOffers() }
        override suspend fun buy(period: SubscriptionPeriod) = result.also {
            if (it == PurchaseResult.BOUGHT) bought = StorePurchase("token", isConfirmed = false)
        }
    }

    private val store = Store(offers = listOf(monthly), result = PurchaseResult.BOUGHT)

    private fun repository(status: HttpStatusCode = HttpStatusCode.OK): SubscriptionRepositoryImpl {
        val config = SubscriptionConfig(app = "weather", url = "https://example.com", product = "assistant", shop = Shop.TEST)
        val client = HttpClient(MockEngine { request ->
            sent += request.url.toString() to request.body.toByteArray().decodeToString()
            respond("{\"paid\":true}", status, headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))
        }) { subscriptionServer(config.url, Json) }
        return SubscriptionRepositoryImpl(store, SubscriptionDataSource(config, client))
    }

    private suspend fun SubscriptionRepositoryImpl.refreshed(): Subscription {
        refresh()
        return subscription.value
    }

    @Test
    fun `it is offered with the price of the store, or not at all`() = runTest {
        val repository = repository()
        assertEquals(Subscription.Loading, repository.subscription.value)
        assertEquals(Subscription.Offered(listOf(monthly)), repository.refreshed())
        store.offers = emptyList()
        assertEquals(Subscription.Unavailable, repository.refreshed())
        assertTrue(sent.isEmpty())
    }

    @Test
    fun `the server hears about a purchase right away`() = runTest {
        val repository = repository()
        assertEquals(PurchaseResult.BOUGHT, repository.buy(SubscriptionPeriod.MONTH))
        assertEquals(Subscription.Active("token"), repository.subscription.value)
        assertEquals(listOf("https://example.com/v1/subscription" to "{\"app\":\"weather\",\"token\":\"token\"}"), sent)
    }

    @Test
    fun `the server hears about it until it has confirmed it`() = runTest {
        val repository = repository(HttpStatusCode.BadGateway)
        repository.buy(SubscriptionPeriod.MONTH)
        assertEquals(Subscription.Active("token"), repository.refreshed())
        assertEquals(2, sent.size)
        store.bought = StorePurchase("token", isConfirmed = true)
        repository.refresh()
        assertEquals(2, sent.size)
    }

    @Test
    fun `nothing changes when the user cancels`() = runTest {
        val repository = repository()
        val before = repository.refreshed()
        store.result = PurchaseResult.CANCELED
        assertEquals(PurchaseResult.CANCELED, repository.buy(SubscriptionPeriod.YEAR))
        assertEquals(before, repository.subscription.value)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `an answer from before a purchase doesn't hide it`() = runTest {
        val repository = repository()
        val slow = CompletableDeferred<Unit>()
        store.beforeOffers = { slow.await() }
        val before = launch { repository.refresh() }
        runCurrent()
        store.bought = StorePurchase("token", isConfirmed = true)
        val after = launch { repository.refresh() }
        runCurrent()
        slow.complete(Unit)
        joinAll(before, after)
        assertEquals(Subscription.Active("token"), repository.subscription.value)
    }

    @Test
    fun `without the store the last answer stays`() = runTest {
        val repository = repository()
        store.isOffline = true
        assertEquals(Subscription.Unavailable, repository.refreshed())
        store.isOffline = false
        store.bought = StorePurchase("token", isConfirmed = true)
        assertEquals(Subscription.Active("token"), repository.refreshed())
        store.isOffline = true
        assertEquals(Subscription.Active("token"), repository.refreshed())
    }
}
