package al.bruno.weather.presentation.settings.city

import al.bruno.weather.core.viewmodel.Latest
import al.bruno.weather.core.viewmodel.UIEffect
import al.bruno.weather.core.viewmodel.UIEvent
import al.bruno.weather.core.viewmodel.UIState

/** One-tap choices, known to exist. */
internal val SuggestedCities = listOf("London", "Tirana", "New York", "Paris", "Tokyo")

enum class CityCheck { NONE, CHECKING, NOT_FOUND }

data class CityUIState(
    /** What the user typed or picked. Not shown while [useLocation] is on. */
    val text: String = "",
    /** Open the app with the city at the current location, wherever that is. */
    val useLocation: Boolean = true,
    val hasLocationPermission: Boolean = false,
    val locationDenied: Boolean = false,
    val detecting: Boolean = false,
    val detectedCity: String? = null,
    val check: CityCheck = CityCheck.NONE,
    /** The saved default city, or null for the current location. */
    val savedCity: String? = null,
) : UIState {
    /** The text field: the city found at the current location, until the user changes it. */
    val fieldText: String
        get() = when {
            !useLocation -> text
            hasLocationPermission -> detectedCity.orEmpty()
            else -> ""
        }

    /** False while there is no city to save: nothing typed or picked, and none found at the location. */
    val hasChoice: Boolean
        get() = if (useLocation) hasLocationPermission && detectedCity != null else text.isNotBlank()
}

sealed interface CityUIEvent : UIEvent {
    data object Started : CityUIEvent
    data class PermissionChanged(val granted: Boolean) : CityUIEvent
    /** The user turned down the location question asked from the city selection. */
    data object LocationDenied : CityUIEvent
    data class OnTextChange(val text: String) : CityUIEvent
    data class OnCityPicked(val city: String) : CityUIEvent
    data object OnUseLocation : CityUIEvent
    data object OnSave : CityUIEvent
    /** Closed without saving. */
    data object OnDismiss : CityUIEvent

    // ---- Results: sent only by CityViewModel ----

    data class SavedCityLoaded(val city: String?) : CityUIEvent
    data class CityDetected(val city: String?) : CityUIEvent
    data class CityChecked(val city: String, val found: Boolean) : CityUIEvent
    data class Saved(val city: String?) : CityUIEvent
}

sealed interface CityUIEffect : UIEffect {
    data object Saved : CityUIEffect
}

sealed interface CityCommand {
    data class Track(val event: CityAnalyticsEvent) : CityCommand
    data object LoadSavedCity : CityCommand, Latest
    data object DetectCity : CityCommand, Latest
    data class CheckCity(val city: String) : CityCommand, Latest
    data class SaveCity(val city: String?) : CityCommand, Latest
}
