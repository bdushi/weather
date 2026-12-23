package al.bruno.weather.core.common

import kotlinx.coroutines.CancellationException

/** Runs [block] and returns [fallback] if it fails. Cancellation is always rethrown. */
suspend fun <T> orElse(fallback: T, block: suspend () -> T): T = try {
    block()
} catch (e: CancellationException) {
    throw e
} catch (_: Exception) {
    fallback
}
