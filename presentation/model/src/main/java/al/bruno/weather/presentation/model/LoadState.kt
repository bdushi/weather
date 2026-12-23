package al.bruno.weather.presentation.model

/** Loading status of a screen's main content. */
sealed interface LoadState {
    data object Loading : LoadState
    data object Success : LoadState
    data class Error(
        /** For debugging: technical, and only in English. */
        val message: String?,
        val isNotFound: Boolean = false,
    ) : LoadState
}
