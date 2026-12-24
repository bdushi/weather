package al.bruno.weather.presentation.model

/**
 * A city that matches what is being typed.
 *
 * @property region Where it is, e.g. "Ontario, Canada". Can be empty.
 */
data class CitySuggestionUiModel(
    val name: String,
    val region: String,
    val coordinates: CoordinatesUiModel,
)
