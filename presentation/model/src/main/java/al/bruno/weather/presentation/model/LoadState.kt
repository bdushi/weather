package al.bruno.weather.presentation.model

/**
 * Loading status of a screen's main content.
 *
 * - [NoLocation]: There is no default city, and the current location isn't available.
 * - [Error.message]: For debugging: technical, and only in English.
 */
sealed interface LoadState {
    data object Loading : LoadState
    data object Success : LoadState
    data object NoLocation : LoadState
    data class Error(
        val message: String?,
        val isNotFound: Boolean = false,
    ) : LoadState
}
