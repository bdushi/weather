package al.bruno.weather.data

import al.bruno.domain.weather.model.WeatherModel
import al.bruno.weather.data.di.OpenMeteoForecast
import al.bruno.weather.data.network.WeatherNetworkDataSource
import al.bruno.weather.data.network.model.CoordinatesResponse
import al.bruno.weather.data.network.model.WeatherResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import org.koin.core.annotation.Single

@Single(createdAtStart = false, binds = [WeatherNetworkDataSource::class])
class WeatherDataSource(
    @OpenMeteoForecast private val httpClient: HttpClient,
) : WeatherNetworkDataSource {
    override suspend fun weather(coordinates: CoordinatesResponse, model: WeatherModel): WeatherResponse {
        return httpClient.get("/v1/forecast") {
            parameter("latitude", coordinates.lat)
            parameter("longitude", coordinates.lon)
            parameter("models", model.code)
            parameter("current", VALUES)
            parameter("hourly", VALUES)
            parameter("daily", "temperature_2m_max,temperature_2m_min,sunrise,sunset")
            parameter("forecast_days", FORECAST_DAYS)
            parameter("wind_speed_unit", "ms")
            parameter("timeformat", "unixtime")
            parameter("timezone", "auto")
        }.body()
    }

    private companion object {
        const val FORECAST_DAYS = 6
        const val VALUES = "temperature_2m,apparent_temperature,relative_humidity_2m,pressure_msl,cloud_cover," +
            "wind_speed_10m,wind_direction_10m,wind_gusts_10m,weather_code,is_day,visibility,precipitation_probability"
    }
}
