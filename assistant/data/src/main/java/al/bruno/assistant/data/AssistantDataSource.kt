package al.bruno.assistant.data

import al.bruno.assistant.data.di.Assistant
import al.bruno.assistant.data.network.AssistantNetworkDataSource
import al.bruno.assistant.data.network.model.AnswerLine
import al.bruno.assistant.data.network.model.AskRequest
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.preparePost
import io.ktor.client.request.setBody
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import org.koin.core.annotation.Single

@Single(createdAtStart = false, binds = [AssistantNetworkDataSource::class])
internal class AssistantDataSource(
    @Assistant private val httpClient: HttpClient,
) : AssistantNetworkDataSource {
    override fun ask(request: AskRequest): Flow<AnswerLine> = flow {
        httpClient.preparePost("/v1/ask") { setBody(request) }.execute { emitAll(it.body<Flow<AnswerLine>>()) }
    }
}
