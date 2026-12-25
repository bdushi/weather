package al.bruno.weather.presentation.weather.component

import al.bruno.weather.presentation.weather.di.PlaceForecastFormat
import kotlinx.serialization.SerializationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.koin.core.annotation.Single

/**
 * What the assistant looked up for its answer, sent by `server/src/forecast.js`.
 *
 * @property elevation In meters.
 */
@Serializable
internal data class PlaceForecast(val place: String, val elevation: Int, val days: List<DayForecast>)

/**
 * @property date Like 2026-12-27.
 * @property sunrise Like the other times, in the local time of the place: 07:03.
 */
@Serializable
internal data class DayForecast(val date: String, val sunrise: String, val sunset: String, val hours: List<HourForecast>)

/**
 * @property condition The group of conditions, named like those of OpenWeather.
 * @property icon The name of OpenWeather's icon.
 * @property temperature In °C.
 * @property wind In m/s.
 * @property visibility In meters.
 */
@Serializable
internal data class HourForecast(
    val time: String,
    val condition: String,
    val icon: String,
    val temperature: Double,
    val wind: Double? = null,
    val visibility: Double? = null,
)

/** Reads a [PlaceForecast], or null when a newer server sends something else. */
@Single(createdAtStart = false)
internal class PlaceForecastReader(@PlaceForecastFormat private val json: Json) {
    fun read(text: String): PlaceForecast? = try {
        json.decodeFromString<PlaceForecast>(text)
    } catch (_: SerializationException) {
        null
    }
}
