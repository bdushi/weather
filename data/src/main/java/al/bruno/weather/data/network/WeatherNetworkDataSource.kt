package al.bruno.weather.data.network

import al.bruno.domain.weather.model.WeatherModel
import al.bruno.weather.data.network.model.CoordinatesResponse
import al.bruno.weather.data.network.model.WeatherResponse

/** The weather now and in the next days, all from one [WeatherModel]. */
interface WeatherNetworkDataSource {
    suspend fun weather(coordinates: CoordinatesResponse, model: WeatherModel): WeatherResponse
}
