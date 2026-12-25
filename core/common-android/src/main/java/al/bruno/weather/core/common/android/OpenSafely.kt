package al.bruno.weather.core.common.android

import androidx.compose.ui.platform.UriHandler

/** Opens [uri], or does nothing on a phone without an app for it, such as a browser. */
fun UriHandler.openSafely(uri: String) {
    try {
        openUri(uri)
    } catch (_: IllegalArgumentException) {
    }
}
