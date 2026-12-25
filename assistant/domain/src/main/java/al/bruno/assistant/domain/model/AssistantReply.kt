package al.bruno.assistant.domain.model

/**
 * One step of an answer, which arrives while it is being written.
 *
 * - [Text]: The next piece.
 * - [Data]: Something the app can show next to the answer, as JSON. Only the app and its server know what it is.
 * - [Done] and [Failed]: Nothing comes after these.
 */
sealed interface AssistantReply {
    data class Text(val piece: String) : AssistantReply
    data class Data(val json: String) : AssistantReply
    data object Done : AssistantReply
    data class Failed(val error: AssistantError) : AssistantReply
}

/**
 * - [DAILY_LIMIT]: No more questions for this user today.
 * - [MONTHLY_LIMIT]: No more questions for this user this month.
 * - [BUSY]: No more questions for anyone today.
 * - [OFF_TOPIC]: The assistant doesn't help with this. The question is not counted.
 * - [PAUSED]: No more questions for this installation today, after too many that were [OFF_TOPIC].
 */
enum class AssistantError { DAILY_LIMIT, MONTHLY_LIMIT, BUSY, OFF_TOPIC, PAUSED, OTHER }
