package al.bruno.assistant.domain.model

/**
 * @property context What the assistant has to know to answer, as text.
 * @property language The code of the language to answer in.
 * @property history The questions before this one, oldest first.
 */
internal data class AssistantQuestion(
    val question: String,
    val context: String,
    val language: String,
    val history: List<AssistantTurn> = emptyList(),
)

internal data class AssistantTurn(val question: String, val answer: String)
