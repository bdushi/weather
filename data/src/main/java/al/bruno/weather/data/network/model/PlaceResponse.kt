package al.bruno.weather.data.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** A city found by OpenWeather. Its answer also has the weather, which is not used. */
@Serializable
data class PlaceResponse(
    @SerialName("coord")
    val coordinates: CoordinatesResponse,
    @SerialName("sys")
    val sys: SysResponse = SysResponse(),
    @SerialName("id")
    val id: Long,
    @SerialName("name")
    val name: String
)
