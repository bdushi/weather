package al.bruno.domain.weather.model

/**
 * A city that matches what is being typed.
 *
 * @property region Where it is, e.g. "Ontario, Canada". Can be empty.
 */
data class CitySuggestion(
    val name: String,
    val region: String,
    val coordinates: Coordinates,
)
