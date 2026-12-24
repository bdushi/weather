package al.bruno.domain.weather.model

/**
 * An earlier search.
 *
 * @property region Where the city is, to tell cities with the same name apart. Empty when the name was typed.
 * @property coordinates The exact place, or null when only the name is known.
 */
data class CacheSearch(
    val id: Long,
    val query: String,
    val region: String = "",
    val coordinates: Coordinates? = null,
)
