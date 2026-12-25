package al.bruno.assistant.data.network.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

/** One line of the server's answer. Only one of the fields is set. */
@Serializable
internal data class AnswerLine(
    val text: String? = null,
    val data: JsonObject? = null,
    val done: Boolean = false,
    val error: String? = null,
)
