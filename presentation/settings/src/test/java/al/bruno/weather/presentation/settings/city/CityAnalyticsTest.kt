package al.bruno.weather.presentation.settings.city

import al.bruno.weather.core.analytics.Event
import al.bruno.weather.core.analytics.InMemoryAnalyticsHistory
import al.bruno.weather.core.analytics.LoggingAnalyticsService
import al.bruno.weather.core.analytics.buildAnalytics
import al.bruno.weather.core.analytics.invoke
import al.bruno.weather.core.logging.Logging
import org.junit.Assert.assertEquals
import org.junit.Test

class CityAnalyticsTest {

    private fun sent(event: Event?): Pair<String, Map<String, String>>? {
        val history = InMemoryAnalyticsHistory()
        val analytics = buildAnalytics { service(LoggingAnalyticsService(Logging.NONE)); history(history) }
        event?.let { analytics(it) }
        return history.events().singleOrNull()?.let { it.name to it.properties }
    }

    private fun sent(event: CityUIEvent, state: CityUIState = CityUIState()) =
        sent(CityReducer.reduce(state, event).commands.filterIsInstance<CityCommand.Track>().singleOrNull()?.event)

    private fun checking(city: String) = CityUIState(text = city, useLocation = false, check = CityCheck.CHECKING)

    @Test
    fun `the default city is sent as its type only`() {
        assertEquals("default_city_chosen" to mapOf("type" to "city"), sent(CityUIEvent.Saved("Oslo")))
        assertEquals("default_city_chosen" to mapOf("type" to "location"), sent(CityUIEvent.Saved(null)))
    }

    @Test
    fun `only a city that was not found is sent`() {
        val none = emptyMap<String, String>()
        assertEquals("default_city_not_found" to none, sent(CityUIEvent.CityChecked("Osloo", found = false), checking("Osloo")))
        assertEquals(null, sent(CityUIEvent.CityChecked("Oslo", found = true), checking("Oslo")))
        assertEquals("default_city_location_denied" to none, sent(CityUIEvent.LocationDenied))
        assertEquals(null, sent(CityUIEvent.OnTextChange("Oslo")))
    }
}
