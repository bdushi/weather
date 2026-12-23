package al.bruno.weather.presentation.weather

import al.bruno.weather.presentation.model.CacheSearchUiModel

/** Work the reducer asks the executor (WeatherViewModel) to do. Never seen by the UI. */
sealed interface WeatherCommand {
    data class Track(val event: WeatherAnalyticsEvent) : WeatherCommand
    data object ObserveHistory : WeatherCommand
    data object ObserveSettings : WeatherCommand
    /** Reports when the default city is changed in the settings. */
    data object ObserveDefaultCity : WeatherCommand
    data class SaveTemperatureStyle(val large: Boolean) : WeatherCommand
    /** Finds out where to start: the default city if there is one, else the current location. */
    data class ResolveStart(val requestId: Long) : WeatherCommand
    data class FetchWeather(val requestId: Long, val target: WeatherTarget) : WeatherCommand
    data class SaveQuery(val query: String) : WeatherCommand
    data class DeleteQuery(val item: CacheSearchUiModel) : WeatherCommand
}

sealed interface WeatherTarget {
    data class City(val name: String) : WeatherTarget
    data class Coordinates(val lat: Double, val lon: Double) : WeatherTarget
}
