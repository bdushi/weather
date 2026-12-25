package al.bruno.weather.presentation.weather.component

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlaceForecastReaderTest {

    private val reader = PlaceForecastReader(Json { ignoreUnknownKeys = true })

    @Test
    fun `reads what the server sends`() {
        val hour = """{"time":"09:00","condition":"Clear","icon":"01d","temperature":-8.5,"wind":6.4,"visibility":null}"""
        val day = """{"date":"2026-12-27","sunrise":"07:03","sunset":"16:10","hours":[$hour]}"""
        val forecast = reader.read("""{"place":"Mount Korab","elevation":2764,"days":[$day]}""")
        val hours = listOf(HourForecast("09:00", "Clear", "01d", -8.5, 6.4, null))
        assertEquals(PlaceForecast("Mount Korab", 2764, listOf(DayForecast("2026-12-27", "07:03", "16:10", hours))), forecast)
    }

    @Test
    fun `something else is not shown`() {
        assertNull(reader.read("""{"recipe":"soup"}"""))
        assertNull(reader.read("<html>"))
    }
}
