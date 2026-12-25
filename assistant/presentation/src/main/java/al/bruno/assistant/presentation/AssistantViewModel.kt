package al.bruno.assistant.presentation

import al.bruno.assistant.domain.model.AssistantConsent
import al.bruno.assistant.domain.model.AssistantReply
import al.bruno.assistant.domain.usecase.AskAssistantUseCase
import al.bruno.assistant.domain.usecase.ObserveAssistantConsentUseCase
import al.bruno.assistant.domain.usecase.SetAssistantConsentUseCase
import al.bruno.weather.core.analytics.Analytics
import al.bruno.weather.core.analytics.invoke
import al.bruno.weather.core.common.orElse
import al.bruno.weather.core.viewmodel.MviViewModel
import kotlinx.coroutines.flow.first
import org.koin.core.annotation.KoinViewModel

/** Executor for the assistant. Every decision lives in [AssistantReducer]. */
@KoinViewModel
internal class AssistantViewModel(
    private val askAssistant: AskAssistantUseCase,
    private val observeConsent: ObserveAssistantConsentUseCase,
    private val setConsent: SetAssistantConsentUseCase,
    private val analytics: Analytics,
) : MviViewModel<AssistantUIState, AssistantUIEvent, AssistantUIEffect, AssistantCommand>(
    initialState = AssistantUIState(),
    reducer = AssistantReducer,
    debugChecks = BuildConfig.DEBUG,
) {
    override suspend fun execute(command: AssistantCommand) {
        when (command) {
            is AssistantCommand.Track -> analytics(command.event)
            AssistantCommand.LoadConsent ->
                sendEvent(AssistantUIEvent.ConsentLoaded(given = observeConsent().first() == AssistantConsent.AGREED))
            is AssistantCommand.SaveConsent -> orElse(Unit) { setConsent(command.agreed) }
            is AssistantCommand.Ask -> askAssistant(command.question).collect { reply ->
                sendEvent(
                    when (reply) {
                        is AssistantReply.Text -> AssistantUIEvent.PieceArrived(command.id, reply.piece)
                        is AssistantReply.Data -> AssistantUIEvent.AttachmentArrived(command.id, reply.json)
                        AssistantReply.Done -> AssistantUIEvent.AnswerEnded(command.id, error = null)
                        is AssistantReply.Failed -> AssistantUIEvent.AnswerEnded(command.id, reply.error)
                    }
                )
            }
        }
    }
}
