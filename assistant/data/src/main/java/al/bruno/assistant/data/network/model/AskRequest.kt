package al.bruno.assistant.data.network.model

import kotlinx.serialization.Serializable

@Serializable
internal data class AskRequest(
    val app: String,
    val installId: String,
    val language: String,
    val context: String,
    val question: String,
    val history: List<TurnRequest>,
    val source: String? = null,
    val subscription: String? = null,
)

@Serializable
internal data class TurnRequest(val question: String, val answer: String)
