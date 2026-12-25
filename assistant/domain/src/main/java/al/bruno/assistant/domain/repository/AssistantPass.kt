package al.bruno.assistant.domain.repository

/**
 * What entitles the user to more questions, such as a subscription. Provided by an app that has something like it.
 *
 * - [token]: Goes to the server with every question, and only the server knows what it is worth. Null without one.
 */
fun interface AssistantPass {
    suspend fun token(): String?
}
