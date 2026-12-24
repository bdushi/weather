package al.bruno.weather.presentation.weather

import al.bruno.weather.core.analytics.Event
import al.bruno.weather.core.analytics.InMemoryAnalyticsHistory
import al.bruno.weather.core.analytics.LoggingAnalyticsService
import al.bruno.weather.core.analytics.buildAnalytics
import al.bruno.weather.core.analytics.invoke
import al.bruno.weather.core.logging.Logging
import al.bruno.weather.presentation.model.CacheSearchUiModel
import al.bruno.weather.presentation.weather.preview.PreviewData
import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherAnalyticsTest {

    private fun sent(event: Event?): Pair<String, Map<String, String>>? {
        val history = InMemoryAnalyticsHistory()
        val analytics = buildAnalytics { service(LoggingAnalyticsService(Logging.NONE)); history(history) }
        event?.let { analytics(it) }
        return history.events().singleOrNull()?.let { it.name to it.properties }
    }

    private fun sent(state: WeatherUIState, event: WeatherUIEvent) =
        sent(WeatherReducer.reduce(state, event).commands.filterIsInstance<WeatherCommand.Track>().singleOrNull()?.event)

    private fun loaded(requestId: Long) =
        WeatherUIEvent.WeatherLoaded(requestId, "Oslo", PreviewData.weather, PreviewData.forecast)

    @Test
    fun `a search is sent without the city, and not at all when it is too short`() {
        assertEquals("city_searched" to emptyMap<String, String>(), sent(WeatherUIState(), WeatherUIEvent.Search("Oslo")))
        assertEquals(null, sent(WeatherUIState(), WeatherUIEvent.Search("O")))
    }

    @Test
    fun `taps are sent`() {
        val none = emptyMap<String, String>()
        val oslo = CacheSearchUiModel(id = 1, query = "Oslo")
        assertEquals("recent_search_opened" to none, sent(WeatherUIState(), WeatherUIEvent.OnSelectedItems(oslo)))
        assertEquals("city_suggestion_opened" to none, sent(WeatherUIState(), WeatherUIEvent.OnSuggestionSelected(PreviewData.suggestions.first())))
        assertEquals("recent_search_deleted" to none, sent(WeatherUIState(), WeatherUIEvent.OnDeleteCacheSearch(oslo)))
        assertEquals("retry_tapped" to none, sent(WeatherUIState(), WeatherUIEvent.OnRetry))
        assertEquals(
            "temperature_style_changed" to mapOf("style" to "compact"),
            sent(WeatherUIState(largeTemperature = true), WeatherUIEvent.OnToggleTemperatureStyle),
        )
    }

    @Test
    fun `loaded weather says only what kind of place it is for`() {
        val city = WeatherUIState(requestId = 2, target = WeatherTarget.City("Oslo"))
        val location = WeatherUIState(requestId = 2, target = WeatherTarget.Coordinates(59.9, 10.7))
        val suggestion = WeatherUIState(requestId = 2, target = WeatherTarget.Place("Oslo", "Norway", 59.9, 10.7))
        assertEquals("weather_loaded" to mapOf("place" to "city"), sent(city, loaded(2)))
        assertEquals("weather_loaded" to mapOf("place" to "city"), sent(suggestion, loaded(2)))
        assertEquals("weather_loaded" to mapOf("place" to "location"), sent(location, loaded(2)))
    }

    @Test
    fun `a failure is sent without its message`() {
        val state = WeatherUIState(requestId = 2)
        val notFound = WeatherUIEvent.WeatherFailed(2, "city Osloo not found", isNotFound = true)
        assertEquals("weather_failed" to mapOf("reason" to "city_not_found"), sent(state, notFound))
        assertEquals("weather_failed" to mapOf("reason" to "other"), sent(state, WeatherUIEvent.WeatherFailed(2, "timeout for Oslo")))
    }

    @Test
    fun `results of an older request are not sent`() {
        val state = WeatherUIState(requestId = 2)
        assertEquals(null, sent(state, loaded(1)))
        assertEquals(null, sent(state, WeatherUIEvent.WeatherFailed(1, null)))
        assertEquals(null, sent(state, WeatherUIEvent.LocationUnavailable(1)))
    }

    @Test
    fun `a missing location is sent once, not on every return to the screen`() {
        val state = WeatherUIState(requestId = 1)
        val unavailable = WeatherUIEvent.LocationUnavailable(1)
        assertEquals("location_unavailable" to emptyMap<String, String>(), sent(state, unavailable))
        assertEquals(null, sent(WeatherReducer.reduce(state, unavailable).state, unavailable))
    }
}
