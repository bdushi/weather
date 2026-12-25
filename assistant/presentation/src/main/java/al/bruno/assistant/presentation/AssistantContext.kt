package al.bruno.assistant.presentation

/**
 * What the app knows and the assistant needs, given again whenever it changes.
 *
 * @property topic What it is about, such as a city. Another topic starts a new conversation.
 * @property text Sent with every question, at most 8,000 characters.
 */
data class AssistantContext(val topic: String, val text: String)
