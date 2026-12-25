package al.bruno.assistant.data.network

import al.bruno.assistant.data.network.model.AnswerLine
import al.bruno.assistant.data.network.model.AskRequest
import kotlinx.coroutines.flow.Flow

/** The lines of the answer, as they arrive. */
internal interface AssistantNetworkDataSource {
    fun ask(request: AskRequest): Flow<AnswerLine>
}
