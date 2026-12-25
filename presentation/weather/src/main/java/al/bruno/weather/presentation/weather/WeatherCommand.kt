package al.bruno.weather.presentation.weather

import al.bruno.weather.core.viewmodel.Latest
import al.bruno.weather.presentation.model.CacheSearchUiModel

/**
 * Work the reducer asks the executor (WeatherViewModel) to do. Never seen by the UI.
 *
 * - [ObserveDefaultCity]: Reports when the default city is changed in the settings.
 * - [ObserveWeatherModel]: Reports the chosen weather model, and every change.
 * - [ResolveStart]: Finds out where to start: the default city if there is one, else the current location.
 * - [FetchSuggestions]: Finds cities for what is being typed, after a short pause in the typing.
 * - [SaveQuery]: Saves a search, with its exact [place] if that is known.
 */
sealed interface WeatherCommand {
    data class Track(val event: WeatherAnalyticsEvent) : WeatherCommand
    data object ObserveHistory : WeatherCommand, Latest
    data object ObserveSettings : WeatherCommand, Latest
    data object ObserveDefaultCity : WeatherCommand, Latest
    data object ObserveWeatherModel : WeatherCommand, Latest
    data class SaveTemperatureStyle(val large: Boolean) : WeatherCommand
    data class ResolveStart(val requestId: Long) : WeatherCommand, Latest
    data class FetchWeather(val requestId: Long, val target: WeatherTarget) : WeatherCommand, Latest
    data class FetchSuggestions(val text: String) : WeatherCommand, Latest
    data class SaveQuery(val query: String, val place: WeatherTarget.Place? = null) : WeatherCommand
    data class DeleteQuery(val item: CacheSearchUiModel) : WeatherCommand
}

/**
 * What to fetch the weather for.
 *
 * - [Place]: A city whose exact place is known, unlike that of [City]: many cities can have the same name.
 * - [Coordinates]: The current location.
 */
sealed interface WeatherTarget {
    data class City(val name: String) : WeatherTarget
    data class Place(val name: String, val region: String, val lat: Double, val lon: Double) : WeatherTarget
    data class Coordinates(val lat: Double, val lon: Double) : WeatherTarget
}
