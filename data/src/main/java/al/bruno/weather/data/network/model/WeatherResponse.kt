package al.bruno.weather.data.network.model

import al.bruno.domain.weather.model.Sky
import java.time.LocalDateTime
import kotlinx.serialization.Contextual
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * The weather of a city, with all times in UTC.
 *
 * @property utcOffset In seconds.
 * @property steps The next five days, in steps of three hours.
 */
@Serializable
data class WeatherResponse(
    @SerialName("city")
    val city: CityResponse,
    @SerialName("utcOffset")
    val utcOffset: Int,
    @SerialName("sunrise")
    @Contextual
    val sunrise: LocalDateTime,
    @SerialName("sunset")
    @Contextual
    val sunset: LocalDateTime,
    @SerialName("now")
    val now: MomentResponse,
    @SerialName("steps")
    val steps: List<MomentResponse>
)

/**
 * @property high Of the whole day, like [low].
 * @property visibility In meters. Not every model has it.
 * @property precipitation How likely rain or snow is, in percent.
 */
@Serializable
data class MomentResponse(
    @SerialName("time")
    @Contextual
    val time: LocalDateTime,
    @SerialName("sky")
    val sky: Sky,
    @SerialName("isDay")
    val isDay: Boolean,
    @SerialName("temperature")
    val temperature: Double,
    @SerialName("feelsLike")
    val feelsLike: Double,
    @SerialName("high")
    val high: Double,
    @SerialName("low")
    val low: Double,
    @SerialName("humidity")
    val humidity: Int,
    @SerialName("pressure")
    val pressure: Int,
    @SerialName("windSpeed")
    val windSpeed: Double,
    @SerialName("windDirection")
    val windDirection: Int,
    @SerialName("gusts")
    val gusts: Double? = null,
    @SerialName("visibility")
    val visibility: Double? = null,
    @SerialName("precipitation")
    val precipitation: Double? = null
)
