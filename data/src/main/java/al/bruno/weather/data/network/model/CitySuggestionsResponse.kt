package al.bruno.weather.data.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Open-Meteo leaves out `results` when nothing matches, and any field it doesn't know.
 */
@Serializable
data class CitySuggestionsResponse(
    @SerialName("results")
    val results: List<CitySuggestionResponse> = emptyList()
)

/**
 * A place found by Open-Meteo.
 *
 * @property featureCode GeoNames code of what this is; those of cities, towns and villages start with PPL.
 */
@Serializable
data class CitySuggestionResponse(
    @SerialName("name")
    val name: String,

    @SerialName("latitude")
    val latitude: Double,

    @SerialName("longitude")
    val longitude: Double,

    @SerialName("feature_code")
    val featureCode: String? = null,

    @SerialName("admin1")
    val region: String? = null,

    @SerialName("country")
    val country: String? = null
)
