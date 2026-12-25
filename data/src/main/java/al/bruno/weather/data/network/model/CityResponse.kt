package al.bruno.weather.data.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** The answer when only the city is asked for. */
@Serializable
data class CityAnswer(
    @SerialName("city")
    val city: CityResponse
)

/** @property country Empty far from any country, such as on the sea. */
@Serializable
data class CityResponse(
    @SerialName("id")
    val id: Long,
    @SerialName("name")
    val name: String,
    @SerialName("country")
    val country: String,
    @SerialName("lat")
    val lat: Double,
    @SerialName("lon")
    val lon: Double
)
