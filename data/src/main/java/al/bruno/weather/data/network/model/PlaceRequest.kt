package al.bruno.weather.data.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Either the name of a city, or a place.
 *
 * @property language Of the city's name in the answer.
 * @property model The code of the weather model. Not needed when only the city is asked for.
 */
@Serializable
data class PlaceRequest(
    @SerialName("language")
    val language: String,
    @SerialName("city")
    val city: String? = null,
    @SerialName("lat")
    val lat: Double? = null,
    @SerialName("lon")
    val lon: Double? = null,
    @SerialName("model")
    val model: String? = null
)
