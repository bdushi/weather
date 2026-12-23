package al.bruno.weather.presentation.weather.component

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime
import java.util.Locale

class WeatherFormatTest {

    @Test
    fun `temperatures are rounded, not cut off`() {
        assertEquals(listOf("9°", "8°", "-3°", "0°"), listOf(8.6, 8.4, -2.7, -0.3).map { it.toDegrees() })
    }

    @Test
    fun `times are shown in the city's time zone, across midnight too`() {
        val utc = LocalDateTime.of(2026, 1, 15, 23, 30)
        assertEquals("00:30", utc.toCityTime(offsetSeconds = 3600))
        assertEquals("18:30", utc.toCityTime(offsetSeconds = -18_000))
        assertEquals("05:00", utc.toCityTime(offsetSeconds = 19_800))
    }

    @Test
    fun `day names are in the given language`() {
        val thursday = LocalDateTime.of(2026, 1, 15, 12, 0)
        assertEquals("Thu 13:00", thursday.toCityDayTime(offsetSeconds = 3600, Locale.ENGLISH))
        assertEquals("gio 13:00", thursday.toCityDayTime(offsetSeconds = 3600, Locale.ITALIAN))
    }

    @Test
    fun `degrees map to the nearest compass point`() {
        assertEquals(
            listOf(0, 1, 2, 4, 6, 7, 0, 0),
            listOf(0, 45, 90, 180, 270, 315, 350, 360).map(::compassPoint),
        )
    }

    @Test
    fun `visibility is shown in kilometers`() {
        assertEquals(listOf("10", "2.5", "0.1"), listOf(10_000, 2_500, 90).map { it.metersToKm(Locale.ENGLISH) })
        assertEquals(listOf("10", "2,5"), listOf(10_000, 2_500).map { it.metersToKm(Locale.GERMAN) })
    }
}
