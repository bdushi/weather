package al.bruno.assistant.domain.repository

import al.bruno.assistant.domain.model.AssistantConsent
import al.bruno.assistant.domain.model.AssistantQuestion
import al.bruno.assistant.domain.model.AssistantReply
import kotlinx.coroutines.flow.Flow

/**
 * - [consent]: Starts with the saved one, then has every change.
 * - [ask]: Sends nothing without consent. Never fails: errors arrive as [AssistantReply.Failed].
 */
interface AssistantRepository {
    val consent: Flow<AssistantConsent>

    fun ask(question: AssistantQuestion): Flow<AssistantReply>

    suspend fun setConsent(agreed: Boolean)
}
