package al.bruno.domain.weather.model

/** @property isDay Whether the sun is up, so that the icon has a sun or a moon. */
data class Condition(val sky: Sky, val isDay: Boolean)
