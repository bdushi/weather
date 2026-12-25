package al.bruno.assistant.presentation

import al.bruno.assistant.domain.model.AssistantQuestion
import al.bruno.assistant.domain.model.AssistantTurn
import al.bruno.assistant.presentation.AssistantCommand.Track
import al.bruno.weather.core.viewmodel.Next
import al.bruno.weather.core.viewmodel.Reducer

private const val MAX_HISTORY = 3
private const val MAX_ANSWER_LENGTH = 4_000

/** The assistant's complete behavior. Pure: no I/O, no coroutines. */
internal object AssistantReducer : Reducer<AssistantUIState, AssistantUIEvent, AssistantUIEffect, AssistantCommand> {

    override fun reduce(
        state: AssistantUIState,
        event: AssistantUIEvent,
    ): Next<AssistantUIState, AssistantUIEffect, AssistantCommand> = when (event) {
        is AssistantUIEvent.ContextShown -> {
            val messages = if (event.context.topic == state.context.topic) state.messages else emptyList()
            Next(
                state.copy(context = event.context, language = event.language, messages = messages),
                commands = if (state.consent != Consent.GIVEN) listOf(AssistantCommand.LoadConsent) else emptyList(),
            )
        }

        is AssistantUIEvent.ConsentLoaded ->
            if (state.consent == Consent.GIVEN) Next(state)
            else Next(state.copy(consent = if (event.given) Consent.GIVEN else Consent.NEEDED))

        AssistantUIEvent.OnAgree -> Next(
            state.copy(consent = Consent.GIVEN),
            commands = listOf(AssistantCommand.SaveConsent(agreed = true), Track(AssistantAnalyticsEvent.ConsentGiven)),
        )

        AssistantUIEvent.OnRefuse -> Next(
            state,
            commands = listOf(AssistantCommand.SaveConsent(agreed = false), Track(AssistantAnalyticsEvent.ConsentRefused)),
        )

        is AssistantUIEvent.OnAsk -> state.ask(event.question.trim())

        AssistantUIEvent.OnRetry -> {
            val failed = state.messages.lastOrNull()?.takeIf { it.error != null }
            if (failed == null) Next(state) else state.copy(messages = state.messages - failed).ask(failed.question)
        }

        is AssistantUIEvent.PieceArrived ->
            Next(state.update(event.id) { it.copy(answer = it.answer + event.piece) })

        is AssistantUIEvent.AttachmentArrived ->
            Next(state.update(event.id) { it.copy(attachments = it.attachments + event.json) })

        is AssistantUIEvent.AnswerEnded -> {
            val isShown = state.messages.any { it.id == event.id }
            val result = event.error?.let(AssistantAnalyticsEvent::Failed) ?: AssistantAnalyticsEvent.Answered
            Next(
                state.update(event.id) { it.copy(isAnswering = false, error = event.error) },
                commands = if (isShown) listOf(Track(result)) else emptyList(),
            )
        }
    }

    private fun AssistantUIState.ask(question: String): Next<AssistantUIState, AssistantUIEffect, AssistantCommand> {
        if (question.isEmpty() || isAnswering || consent != Consent.GIVEN) return Next(this)
        val history = messages.filter { it.error == null && it.answer.isNotBlank() }.takeLast(MAX_HISTORY)
            .map { AssistantTurn(it.question, it.answer.take(MAX_ANSWER_LENGTH)) }
        return Next(
            copy(messages = messages + AssistantMessage(nextId, question), nextId = nextId + 1),
            commands = listOf(
                AssistantCommand.Ask(nextId, AssistantQuestion(question, context.text, language, history, context.source)),
                Track(AssistantAnalyticsEvent.Asked),
            ),
        )
    }

    private fun AssistantUIState.update(id: Int, change: (AssistantMessage) -> AssistantMessage) =
        copy(messages = messages.map { if (it.id == id) change(it) else it })
}
