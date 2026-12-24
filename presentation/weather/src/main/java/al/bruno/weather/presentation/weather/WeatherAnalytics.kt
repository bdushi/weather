package al.bruno.weather.presentation.weather

import al.bruno.weather.core.analytics.Event
import al.bruno.weather.core.analytics.EventConfiguration

/**
 * The weather screen's events, sent with [WeatherCommand.Track].
 * None has the city, the coordinates or an error's text, which can tell where someone is.
 */
sealed class WeatherAnalyticsEvent(override val name: String) : Event {

    data object CitySearched : WeatherAnalyticsEvent("city_searched")
    data object RecentSearchOpened : WeatherAnalyticsEvent("recent_search_opened")
    data object CitySuggestionOpened : WeatherAnalyticsEvent("city_suggestion_opened")
    data object RecentSearchDeleted : WeatherAnalyticsEvent("recent_search_deleted")
    data object RetryTapped : WeatherAnalyticsEvent("retry_tapped")
    data object LocationUnavailable : WeatherAnalyticsEvent("location_unavailable")

    data class TemperatureStyleChanged(val style: Style) : WeatherAnalyticsEvent("temperature_style_changed") {
        override val configuration: EventConfiguration = { set("style", style.value) }
    }

    data class WeatherLoaded(val place: Place) : WeatherAnalyticsEvent("weather_loaded") {
        override val configuration: EventConfiguration = { set("place", place.value) }
    }

    data class WeatherFailed(val reason: Reason) : WeatherAnalyticsEvent("weather_failed") {
        override val configuration: EventConfiguration = { set("reason", reason.value) }
    }

    enum class Style(val value: String) { LARGE("large"), COMPACT("compact") }
    enum class Place(val value: String) { CITY("city"), LOCATION("location") }
    enum class Reason(val value: String) { CITY_NOT_FOUND("city_not_found"), OTHER("other") }
}
