package al.bruno.weather.presentation.settings.city

import al.bruno.weather.core.analytics.Event
import al.bruno.weather.core.analytics.EventConfiguration

/** The city selection's events, sent with [CityCommand.Track]. None has the city, which can tell where someone is. */
sealed class CityAnalyticsEvent(override val name: String) : Event {

    data object NotFound : CityAnalyticsEvent("default_city_not_found")
    data object LocationDenied : CityAnalyticsEvent("default_city_location_denied")

    data class Chosen(val type: Type) : CityAnalyticsEvent("default_city_chosen") {
        override val configuration: EventConfiguration = { set("type", type.value) }
    }

    enum class Type(val value: String) { CITY("city"), LOCATION("location") }
}
