package al.bruno.domain.weather.model

/**
 * The city the app opens with.
 *
 * @property coordinates The exact place, or null when only the name is known.
 */
data class DefaultCity(
    val name: String,
    val coordinates: Coordinates? = null,
)
