package al.bruno.domain.weather.repository

import al.bruno.domain.weather.model.CityWeather
import al.bruno.domain.weather.model.Result

/**
 * Finds the city by its name (`q`) or its place (`lat` and `lon`).
 *
 * - [weather]: From the weather model chosen in the settings.
 * - [cityName]: Only checks the city, in the app's language.
 */
interface WeatherRepository {
    suspend fun weather(query: Map<String, String>): Result<CityWeather>
    suspend fun cityName(query: Map<String, String>): Result<String>
}
