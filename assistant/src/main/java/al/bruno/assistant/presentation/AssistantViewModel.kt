package al.bruno.assistant.presentation

import al.bruno.assistant.BuildConfig
import al.bruno.assistant.domain.model.AssistantReply
import al.bruno.assistant.domain.usecase.AskAssistantUseCase
import al.bruno.assistant.domain.usecase.GiveAssistantConsentUseCase
import al.bruno.assistant.domain.usecase.HasAssistantConsentUseCase
import al.bruno.weather.core.analytics.Analytics
import al.bruno.weather.core.analytics.invoke
import al.bruno.weather.core.common.orElse
import al.bruno.weather.core.viewmodel.MviViewModel
import org.koin.core.annotation.KoinViewModel

/** Executor for the assistant. Every decision lives in [AssistantReducer]. */
@KoinViewModel
internal class AssistantViewModel(
    private val askAssistant: AskAssistantUseCase,
    private val hasConsent: HasAssistantConsentUseCase,
    private val giveConsent: GiveAssistantConsentUseCase,
    private val analytics: Analytics,
) : MviViewModel<AssistantUIState, AssistantUIEvent, AssistantUIEffect, AssistantCommand>(
    initialState = AssistantUIState(),
    reducer = AssistantReducer,
    debugChecks = BuildConfig.DEBUG,
) {
    override suspend fun execute(command: AssistantCommand) {
        when (command) {
            is AssistantCommand.Track -> analytics(command.event)
            AssistantCommand.LoadConsent -> sendEvent(AssistantUIEvent.ConsentLoaded(orElse(false) { hasConsent() }))
            AssistantCommand.SaveConsent -> orElse(Unit) { giveConsent() }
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
