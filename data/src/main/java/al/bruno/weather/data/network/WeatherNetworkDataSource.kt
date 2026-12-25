package al.bruno.weather.data.network

import al.bruno.domain.weather.model.WeatherModel
import al.bruno.weather.data.network.model.CityAnswer
import al.bruno.weather.data.network.model.WeatherResponse

/**
 * Finds the city with the name `q`, or the one at `lat` and `lon`.
 *
 * - [weather]: The weather now and in the next days, all from one [WeatherModel].
 */
interface WeatherNetworkDataSource {
    suspend fun weather(query: Map<String, String>, model: WeatherModel): WeatherResponse
    suspend fun city(query: Map<String, String>): CityAnswer
}
