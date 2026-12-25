package al.bruno.assistant.presentation

import al.bruno.assistant.domain.model.AssistantError
import al.bruno.assistant.domain.model.AssistantTurn
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AssistantReducerTest {

    private val tirana = AssistantContext("Tirana", "12 degrees", source = "gfs")
    private val ready = AssistantUIState(consent = Consent.GIVEN, context = tirana, language = "sq")

    private fun AssistantUIState.after(vararg events: AssistantUIEvent) =
        events.fold(this) { state, event -> AssistantReducer.reduce(state, event).state }

    private fun AssistantUIState.asks(event: AssistantUIEvent) =
        AssistantReducer.reduce(this, event).commands.filterIsInstance<AssistantCommand.Ask>()

    @Test
    fun `nothing is asked before the user agrees`() {
        val asked = AssistantUIEvent.OnAsk("Hike?")
        assertTrue(ready.copy(consent = Consent.LOADING).asks(asked).isEmpty())
        val needed = ready.copy(consent = Consent.NEEDED)
        assertTrue(needed.asks(asked).isEmpty())
        assertEquals(1, needed.after(AssistantUIEvent.OnAgree).asks(asked).size)
    }

    @Test
    fun `agreeing in the settings counts the next time the assistant opens`() {
        val opened = AssistantUIEvent.ContextShown(tirana, "sq")
        val needed = AssistantReducer.reduce(ready.copy(consent = Consent.NEEDED), opened)
        assertEquals(listOf(AssistantCommand.LoadConsent), needed.commands)
        assertEquals(Consent.GIVEN, needed.state.after(AssistantUIEvent.ConsentLoaded(given = true)).consent)
    }

    @Test
    fun `refusing is saved, and nothing can be asked`() {
        val refused = AssistantReducer.reduce(ready.copy(consent = Consent.NEEDED), AssistantUIEvent.OnRefuse)
        assertTrue(AssistantCommand.SaveConsent(agreed = false) in refused.commands)
        assertTrue(refused.state.asks(AssistantUIEvent.OnAsk("Hike?")).isEmpty())
    }

    @Test
    fun `a question goes out with the context, the language and the answered questions`() {
        val state = ready.after(
            AssistantUIEvent.OnAsk("Hike?"),
            AssistantUIEvent.PieceArrived(0, "Yes, "),
            AssistantUIEvent.PieceArrived(0, "go"),
            AssistantUIEvent.AnswerEnded(0, error = null),
            AssistantUIEvent.OnAsk("Run?"),
            AssistantUIEvent.AnswerEnded(1, AssistantError.OTHER),
        )
        val question = state.asks(AssistantUIEvent.OnAsk(" And Sunday? ")).single().question
        assertEquals("And Sunday?", question.question)
        assertEquals(listOf("12 degrees", "sq", "gfs"), listOf(question.context, question.language, question.source))
        assertEquals(listOf(AssistantTurn("Hike?", "Yes, go")), question.history)
    }

    @Test
    fun `one question at a time, and no empty ones`() {
        assertTrue(ready.asks(AssistantUIEvent.OnAsk("  ")).isEmpty())
        assertTrue(ready.after(AssistantUIEvent.OnAsk("Hike?")).asks(AssistantUIEvent.OnAsk("Run?")).isEmpty())
    }

    @Test
    fun `another city starts a new conversation, and the old answer is ignored`() {
        val state = ready.after(
            AssistantUIEvent.OnAsk("Hike?"),
            AssistantUIEvent.ContextShown(AssistantContext("Oslo", "snow"), "sq"),
            AssistantUIEvent.OnAsk("Ski?"),
        )
        val late = AssistantReducer.reduce(state, AssistantUIEvent.PieceArrived(0, "old")).state
        assertEquals(state, late)
        assertTrue(AssistantReducer.reduce(state, AssistantUIEvent.AnswerEnded(0, null)).commands.isEmpty())
        assertEquals(listOf("Ski?"), state.messages.map { it.question })
    }

    @Test
    fun `newer weather of the same city keeps the conversation`() {
        val asked = ready.after(AssistantUIEvent.OnAsk("Hike?"))
        val state = asked.after(AssistantUIEvent.ContextShown(tirana.copy(text = "13 degrees"), "sq"))
        assertEquals(asked.messages, state.messages)
        assertEquals("13 degrees", state.context.text)
    }

    @Test
    fun `an attachment belongs to its own question`() {
        val state = ready.after(
            AssistantUIEvent.OnAsk("Hike?"),
            AssistantUIEvent.AttachmentArrived(0, "{}"),
            AssistantUIEvent.AnswerEnded(0, error = null),
            AssistantUIEvent.OnAsk("Run?"),
        )
        assertEquals(listOf(listOf("{}"), emptyList()), state.messages.map { it.attachments })
    }

    @Test
    fun `retry replaces the failed question`() {
        val failed = ready.after(
            AssistantUIEvent.OnAsk("Hike?"),
            AssistantUIEvent.PieceArrived(0, "Ye"),
            AssistantUIEvent.AnswerEnded(0, AssistantError.OTHER),
        )
        val next = AssistantReducer.reduce(failed, AssistantUIEvent.OnRetry)
        val message = next.state.messages.single()
        assertEquals("Hike?" to "", message.question to message.answer)
        assertTrue(message.isAnswering)
        assertTrue(ready.asks(AssistantUIEvent.OnRetry).isEmpty())
    }

    @Test
    fun `analytics say why it failed, but not what was asked`() {
        val state = ready.after(AssistantUIEvent.OnAsk("Hike?"))
        val commands = AssistantReducer.reduce(state, AssistantUIEvent.AnswerEnded(0, AssistantError.BUSY)).commands
        assertEquals(listOf(AssistantCommand.Track(AssistantAnalyticsEvent.Failed(AssistantError.BUSY))), commands)
    }
}
