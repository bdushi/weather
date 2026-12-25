package al.bruno.weather.presentation.weather.component

import al.bruno.weather.presentation.weather.preview.PreviewData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ForecastTextTest {

    private val text = forecastText(PreviewData.weather, PreviewData.forecast)

    @Test
    fun `has now and every step, with the wind like on the screen`() {
        assertEquals(3 + PreviewData.forecast.weather.size, text.lines().size)
        assertTrue(text, text.lines()[3].contains("8°C, feels like 7°C, wind 4 m/s, visibility 10 km, rain or snow 40%"))
    }

    @Test
    fun `fits what the server accepts, also for all five days`() {
        val step = text.lines().last()
        assertTrue(text.length + step.length * 40 < 8_000)
    }

    @Test
    fun `does not tell the coordinates`() {
        val coordinates = PreviewData.weather.coordinates
        assertFalse(text.contains(coordinates.lat.toString()) || text.contains(coordinates.lon.toString()))
    }
}
