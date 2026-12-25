package al.bruno.subscription.data.di

import al.bruno.subscription.data.Shop
import al.bruno.subscription.data.SubscriptionConfig
import al.bruno.subscription.data.store.ClosedStore
import al.bruno.subscription.data.store.CurrentActivity
import al.bruno.subscription.data.store.GooglePlayStore
import al.bruno.subscription.data.store.StoreDataSource
import al.bruno.subscription.data.store.testStore
import android.content.Context
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

/** Needs a [SubscriptionConfig], which the app provides. */
@Module
@ComponentScan("al.bruno.subscription.data")
@Configuration
class SubscriptionDataModule {
    @Single(createdAtStart = false)
    @SubscriptionServer
    fun subscriptionJson(): Json = Json { ignoreUnknownKeys = true }

    @Single(createdAtStart = false)
    @SubscriptionServer
    fun subscriptionClient(config: SubscriptionConfig, @SubscriptionServer json: Json): HttpClient =
        HttpClient(CIO) { subscriptionServer(config.url, json) }

    @Single(createdAtStart = false)
    internal fun store(config: SubscriptionConfig, context: Context, activity: CurrentActivity): StoreDataSource = when (config.shop) {
        Shop.NONE -> ClosedStore
        Shop.TEST -> testStore()
        Shop.GOOGLE_PLAY -> GooglePlayStore(context, config.product, activity)
    }
}

/** Sends every request to the server at [url], with its body as [json]. */
internal fun HttpClientConfig<*>.subscriptionServer(url: String, json: Json) {
    expectSuccess = true
    defaultRequest {
        url(url)
        contentType(ContentType.Application.Json)
    }
    install(ContentNegotiation) { json(json) }
}
