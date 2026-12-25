package al.bruno.assistant.domain.repository

import al.bruno.assistant.domain.model.AssistantQuestion
import al.bruno.assistant.domain.model.AssistantReply
import kotlinx.coroutines.flow.Flow

/**
 * - [ask]: Never fails: errors arrive as [AssistantReply.Failed].
 * - [hasConsent]: Whether the user agreed that questions are sent and used for training.
 */
internal interface AssistantRepository {
    fun ask(question: AssistantQuestion): Flow<AssistantReply>

    suspend fun hasConsent(): Boolean

    suspend fun giveConsent()
}
