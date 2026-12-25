package al.bruno.subscription.data.network

import al.bruno.subscription.data.SubscriptionConfig
import al.bruno.subscription.data.di.SubscriptionServer
import al.bruno.subscription.data.network.model.ConfirmationRequest
import al.bruno.subscription.data.network.model.ConfirmationResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import org.koin.core.annotation.Single

@Single(createdAtStart = false, binds = [SubscriptionNetworkDataSource::class])
internal class SubscriptionDataSource(
    private val config: SubscriptionConfig,
    @SubscriptionServer private val httpClient: HttpClient,
) : SubscriptionNetworkDataSource {
    override suspend fun confirm(token: String): Boolean =
        httpClient.post("/v1/subscription") { setBody(ConfirmationRequest(config.app, token)) }.body<ConfirmationResponse>().paid
}
