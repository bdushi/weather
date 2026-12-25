package al.bruno.weather.presentation.weather.component

import al.bruno.domain.weather.model.Sky
import al.bruno.weather.presentation.weather.di.PlaceForecastModule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlaceForecastReaderTest {

    private val reader = PlaceForecastReader(PlaceForecastModule().placeForecastJson())

    @Test
    fun `reads what the server sends`() {
        val hour = """{"time":"09:00","sky":"mostly_clear","isDay":true,"temperature":-8.5,"wind":6.4,"visibility":null}"""
        val day = """{"date":"2026-12-27","sunrise":"07:03","sunset":"16:10","hours":[$hour]}"""
        val forecast = reader.read("""{"place":"Mount Korab","elevation":2764,"days":[$day]}""")
        val hours = listOf(HourForecast("09:00", Sky.MOSTLY_CLEAR, true, -8.5, 6.4, null))
        assertEquals(PlaceForecast("Mount Korab", 2764, listOf(DayForecast("2026-12-27", "07:03", "16:10", hours))), forecast)
    }

    @Test
    fun `something else is not shown`() {
        assertNull(reader.read("""{"recipe":"soup"}"""))
        assertNull(reader.read("<html>"))
        val hour = """{"time":"09:00","sky":"frogs","isDay":true,"temperature":1}"""
        val day = """{"date":"2026-12-27","sunrise":"07:03","sunset":"16:10","hours":[$hour]}"""
        assertNull(reader.read("""{"place":"Mount Korab","elevation":2764,"days":[$day]}"""))
    }
}
