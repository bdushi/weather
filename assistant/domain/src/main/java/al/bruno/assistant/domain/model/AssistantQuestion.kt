package al.bruno.assistant.domain.model

/**
 * @property context What the assistant has to know to answer, as text.
 * @property language The code of the language to answer in.
 * @property history The questions before this one, oldest first.
 * @property source Where the server should look things up, or null to leave it to the server.
 */
data class AssistantQuestion(
    val question: String,
    val context: String,
    val language: String,
    val history: List<AssistantTurn> = emptyList(),
    val source: String? = null,
)

data class AssistantTurn(val question: String, val answer: String)
