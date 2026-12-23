package al.bruno.weather.presentation.weather.component

import al.bruno.weather.presentation.weather.preview.PreviewData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class WeatherMomentTest {

    @Test
    fun `moments start with now, then follow the forecast in local time`() {
        val moments = moments(PreviewData.weather, PreviewData.forecast, Locale.ENGLISH)
        assertEquals(PreviewData.forecast.weather.size + 1, moments.size)
        assertTrue(moments.first().isNow)
        assertTrue(moments[1].time!!.endsWith(" 13:00"))
    }
}
