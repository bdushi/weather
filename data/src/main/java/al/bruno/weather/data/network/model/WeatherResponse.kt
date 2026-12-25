package al.bruno.weather.data.network.model

import java.time.LocalDateTime
import kotlinx.serialization.Contextual
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** The weather of Open-Meteo, with all times in UTC. */
@Serializable
data class WeatherResponse(
    @SerialName("utc_offset_seconds")
    val utcOffsetSeconds: Int,
    @SerialName("current")
    val current: HourResponse,
    @SerialName("hourly")
    val hourly: HoursResponse,
    @SerialName("daily")
    val daily: DaysResponse
)

/**
 * @property weatherCode A code of the WMO.
 * @property isDay 1 between sunrise and sunset, else 0.
 * @property visibility In meters. Not every model has it.
 */
@Serializable
data class HourResponse(
    @SerialName("time")
    @Contextual
    val time: LocalDateTime,
    @SerialName("temperature_2m")
    val temperature: Double,
    @SerialName("apparent_temperature")
    val feelsLike: Double,
    @SerialName("relative_humidity_2m")
    val humidity: Double,
    @SerialName("pressure_msl")
    val pressure: Double,
    @SerialName("cloud_cover")
    val cloudCover: Double,
    @SerialName("wind_speed_10m")
    val windSpeed: Double,
    @SerialName("wind_direction_10m")
    val windDirection: Double,
    @SerialName("weather_code")
    val weatherCode: Int,
    @SerialName("is_day")
    val isDay: Int,
    @SerialName("wind_gusts_10m")
    val gust: Double? = null,
    @SerialName("visibility")
    val visibility: Double? = null,
    @SerialName("precipitation_probability")
    val precipitationProbability: Double? = null
)

/**
 * One list for each value, all as long as [time].
 *
 * [toHours] leaves out hours the model doesn't reach.
 */
@Serializable
data class HoursResponse(
    @SerialName("time")
    val time: List<@Contextual LocalDateTime>,
    @SerialName("temperature_2m")
    val temperature: List<Double?>,
    @SerialName("apparent_temperature")
    val feelsLike: List<Double?>,
    @SerialName("relative_humidity_2m")
    val humidity: List<Double?>,
    @SerialName("pressure_msl")
    val pressure: List<Double?>,
    @SerialName("cloud_cover")
    val cloudCover: List<Double?>,
    @SerialName("wind_speed_10m")
    val windSpeed: List<Double?>,
    @SerialName("wind_direction_10m")
    val windDirection: List<Double?>,
    @SerialName("weather_code")
    val weatherCode: List<Int?>,
    @SerialName("is_day")
    val isDay: List<Int?>,
    @SerialName("wind_gusts_10m")
    val gust: List<Double?>,
    @SerialName("visibility")
    val visibility: List<Double?>,
    @SerialName("precipitation_probability")
    val precipitationProbability: List<Double?>
) {
    fun toHours(): List<HourResponse> = time.indices.mapNotNull { i ->
        HourResponse(
            time = time[i],
            temperature = temperature[i] ?: return@mapNotNull null,
            feelsLike = feelsLike[i] ?: return@mapNotNull null,
            humidity = humidity[i] ?: return@mapNotNull null,
            pressure = pressure[i] ?: return@mapNotNull null,
            cloudCover = cloudCover[i] ?: return@mapNotNull null,
            windSpeed = windSpeed[i] ?: return@mapNotNull null,
            windDirection = windDirection[i] ?: return@mapNotNull null,
            weatherCode = weatherCode[i] ?: return@mapNotNull null,
            isDay = isDay[i] ?: return@mapNotNull null,
            gust = gust[i],
            visibility = visibility[i],
            precipitationProbability = precipitationProbability[i],
        )
    }
}

/** @property time When each day starts. */
@Serializable
data class DaysResponse(
    @SerialName("time")
    val time: List<@Contextual LocalDateTime>,
    @SerialName("temperature_2m_max")
    val high: List<Double?>,
    @SerialName("temperature_2m_min")
    val low: List<Double?>,
    @SerialName("sunrise")
    val sunrise: List<@Contextual LocalDateTime>,
    @SerialName("sunset")
    val sunset: List<@Contextual LocalDateTime>
)
