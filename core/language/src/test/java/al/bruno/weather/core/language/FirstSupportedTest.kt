package al.bruno.weather.core.language

import al.bruno.domain.weather.language.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class FirstSupportedTest {

    private fun firstSupported(vararg tags: String) = tags.map(Locale::forLanguageTag).firstSupported()

    @Test
    fun `the first translated language wins, whatever its country`() {
        assertEquals(AppLanguage.GERMAN, firstSupported("de-AT", "en-US"))
        assertEquals(AppLanguage.ALBANIAN, firstSupported("ja-JP", "sq-XK", "en-US"))
    }

    @Test
    fun `no translated language gives none`() {
        assertEquals(null, firstSupported("ja-JP"))
        assertEquals(null, firstSupported())
    }
}
