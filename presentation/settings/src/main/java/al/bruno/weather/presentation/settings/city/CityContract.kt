package al.bruno.weather.presentation.settings.city

import al.bruno.domain.weather.model.CitySuggestion
import al.bruno.domain.weather.model.Coordinates
import al.bruno.weather.core.viewmodel.Latest
import al.bruno.weather.core.viewmodel.UIEffect
import al.bruno.weather.core.viewmodel.UIEvent
import al.bruno.weather.core.viewmodel.UIState

/** One-tap choices, known to exist. */
internal val SuggestedCities = listOf("London", "Tirana", "New York", "Paris", "Tokyo")

enum class CityCheck { NONE, CHECKING, NOT_FOUND }

/**
 * The city selection.
 *
 * @property text What the user typed or picked. Not shown while [useLocation] is on.
 * @property useLocation Open the app with the city at the current location, wherever that is.
 * @property savedCity The saved default city, or null for the current location.
 * @property suggestedCity The city offered for what is being typed.
 * @property offeredCity The [suggestedCity], while it starts with [text].
 * @property hint The gray rest of [offeredCity] after [text].
 * @property fieldText The text field: the city found at the current location, until the user changes it.
 * @property hasChoice False while there is no city to save: nothing typed or picked, and none found at the
 *   location.
 */
data class CityUIState(
    val text: String = "",
    val useLocation: Boolean = true,
    val hasLocationPermission: Boolean = false,
    val locationDenied: Boolean = false,
    val detecting: Boolean = false,
    val detectedCity: String? = null,
    val check: CityCheck = CityCheck.NONE,
    val savedCity: String? = null,
    val suggestedCity: CitySuggestion? = null,
) : UIState {
    val fieldText: String
        get() = when {
            !useLocation -> text
            hasLocationPermission -> detectedCity.orEmpty()
            else -> ""
        }

    val offeredCity: CitySuggestion?
        get() = suggestedCity.takeIf { !useLocation && it?.name?.restAfter(text) != null }

    val hint: String
        get() = offeredCity?.name?.restAfter(text).orEmpty()

    val hasChoice: Boolean
        get() = if (useLocation) hasLocationPermission && detectedCity != null else text.isNotBlank()
}

/**
 * What can happen in the city selection.
 *
 * - [LocationDenied]: The user turned down the location question asked from the city selection.
 * - [OnSave]: Also accepts the hint: what is shown is what is saved.
 * - [OnDismiss]: Closed without saving.
 */
sealed interface CityUIEvent : UIEvent {
    data object Started : CityUIEvent
    data class PermissionChanged(val granted: Boolean) : CityUIEvent
    data object LocationDenied : CityUIEvent
    data class OnTextChange(val text: String) : CityUIEvent
    data class OnCityPicked(val city: String) : CityUIEvent
    data object OnUseLocation : CityUIEvent
    data object OnSave : CityUIEvent
    data object OnDismiss : CityUIEvent

    // ---- Results: sent only by CityViewModel ----

    data class SavedCityLoaded(val city: String?) : CityUIEvent
    data class CitiesSuggested(val text: String, val cities: List<CitySuggestion>) : CityUIEvent
    data class CityDetected(val city: String?) : CityUIEvent
    data class CityChecked(val city: String, val found: Boolean) : CityUIEvent
    data class Saved(val city: String?) : CityUIEvent
}

sealed interface CityUIEffect : UIEffect {
    data object Saved : CityUIEffect
}

/**
 * What the executor does for the reducer.
 *
 * - [SuggestCities]: Finds cities for what is being typed, after a short pause in the typing.
 * - [SaveCity]: Without coordinates, the city is looked up by its name later.
 */
sealed interface CityCommand {
    data class Track(val event: CityAnalyticsEvent) : CityCommand
    data object LoadSavedCity : CityCommand, Latest
    data object DetectCity : CityCommand, Latest
    data class SuggestCities(val text: String) : CityCommand, Latest
    data class CheckCity(val city: String) : CityCommand, Latest
    data class SaveCity(val city: String?, val coordinates: Coordinates? = null) : CityCommand, Latest
}
