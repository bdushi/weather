package al.bruno.assistant.presentation

import al.bruno.assistant.domain.model.AssistantError
import al.bruno.assistant.domain.model.AssistantQuestion
import al.bruno.weather.core.viewmodel.Latest
import al.bruno.weather.core.viewmodel.UIEffect
import al.bruno.weather.core.viewmodel.UIEvent
import al.bruno.weather.core.viewmodel.UIState

internal enum class Consent { LOADING, NEEDED, GIVEN }

/**
 * A question with as much of its answer as has arrived.
 *
 * @property attachments What came with the answer for the app to show, as JSON.
 * @property error Why the answer is missing or not complete.
 */
internal data class AssistantMessage(
    val id: Int,
    val question: String,
    val answer: String = "",
    val attachments: List<String> = emptyList(),
    val isAnswering: Boolean = true,
    val error: AssistantError? = null,
)

/**
 * @property nextId Never starts again, so that an old answer can't end up in a new conversation.
 */
internal data class AssistantUIState(
    val consent: Consent = Consent.LOADING,
    val context: AssistantContext = AssistantContext(topic = "", text = ""),
    val language: String = "",
    val messages: List<AssistantMessage> = emptyList(),
    val nextId: Int = 0,
) : UIState {
    val isAnswering: Boolean get() = messages.lastOrNull()?.isAnswering == true
}

/**
 * - [ContextShown]: The screen was opened, or what it is about changed.
 * - [OnRetry]: Asks the last question again.
 */
internal sealed interface AssistantUIEvent : UIEvent {
    data class ContextShown(val context: AssistantContext, val language: String) : AssistantUIEvent
    data object OnAgree : AssistantUIEvent
    data object OnRefuse : AssistantUIEvent
    data class OnAsk(val question: String) : AssistantUIEvent
    data object OnRetry : AssistantUIEvent

    data class ConsentLoaded(val given: Boolean) : AssistantUIEvent
    data class PieceArrived(val id: Int, val piece: String) : AssistantUIEvent
    data class AttachmentArrived(val id: Int, val json: String) : AssistantUIEvent
    data class AnswerEnded(val id: Int, val error: AssistantError?) : AssistantUIEvent
}

/** The assistant has no one-shot effects. */
internal sealed interface AssistantUIEffect : UIEffect

internal sealed interface AssistantCommand {
    data class Track(val event: AssistantAnalyticsEvent) : AssistantCommand
    data object LoadConsent : AssistantCommand
    data class SaveConsent(val agreed: Boolean) : AssistantCommand
    data class Ask(val id: Int, val question: AssistantQuestion) : AssistantCommand, Latest
}
