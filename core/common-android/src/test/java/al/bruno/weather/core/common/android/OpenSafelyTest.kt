package al.bruno.weather.core.common.android

import androidx.compose.ui.platform.UriHandler
import org.junit.Assert.assertEquals
import org.junit.Test

class OpenSafelyTest {

    private val opened = mutableListOf<String>()

    private fun handler(hasBrowser: Boolean) = object : UriHandler {
        override fun openUri(uri: String) {
            require(hasBrowser)
            opened += uri
        }
    }

    @Test
    fun `opens the link, and does nothing without a browser`() {
        handler(hasBrowser = true).openSafely("https://open-meteo.com")
        handler(hasBrowser = false).openSafely("https://www.geonames.org")
        assertEquals(listOf("https://open-meteo.com"), opened)
    }
}
