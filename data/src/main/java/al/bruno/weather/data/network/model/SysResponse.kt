package al.bruno.weather.data.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** @property country Missing far from any country, such as on the sea. */
@Serializable
data class SysResponse(
    @SerialName("country")
    val country: String = ""
)
