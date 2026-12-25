package al.bruno.assistant

/**
 * Provided by the app that uses the assistant.
 *
 * @property app The name of the app in the server's `apps.js`, which holds its instructions.
 * @property url The address of the server. Empty when there is none.
 * @property isAvailable Whether the app should show the assistant.
 */
data class AssistantConfig(val app: String, val url: String) {
    val isAvailable: Boolean get() = url.isNotEmpty()
}
