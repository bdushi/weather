package al.bruno.weather.presentation.settings.city

import al.bruno.weather.core.viewmodel.Next
import al.bruno.weather.core.viewmodel.Reducer

/** The city selection's complete behavior. Pure: no I/O, no coroutines. */
internal object CityReducer : Reducer<CityUIState, CityUIEvent, CityUIEffect, CityCommand> {

    override fun reduce(state: CityUIState, event: CityUIEvent): Next<CityUIState, CityUIEffect, CityCommand> =
        when (event) {
            CityUIEvent.Started -> Next(state, commands = listOf(CityCommand.LoadSavedCity))

            is CityUIEvent.PermissionChanged ->
                if (event.granted) Next(
                    state.copy(hasLocationPermission = true, locationDenied = false, detecting = true),
                    commands = listOf(CityCommand.DetectCity),
                )
                else Next(state.copy(hasLocationPermission = false, detecting = false, detectedCity = null))

            CityUIEvent.LocationDenied -> Next(
                state.copy(locationDenied = true, check = CityCheck.NONE),
                commands = listOf(CityCommand.Track(CityAnalyticsEvent.LocationDenied)),
            )

            is CityUIEvent.OnTextChange -> Next(state.withCity(event.text))
            is CityUIEvent.OnCityPicked -> Next(state.withCity(event.city))
            CityUIEvent.OnUseLocation -> {
                val next = state.copy(text = "", useLocation = true, locationDenied = false, check = CityCheck.NONE)
                // Not found before: try again
                if (state.hasLocationPermission && state.detectedCity == null && !state.detecting)
                    Next(next.copy(detecting = true), commands = listOf(CityCommand.DetectCity))
                else Next(next)
            }

            CityUIEvent.OnSave -> {
                val city = state.text.trim()
                when {
                    state.check == CityCheck.CHECKING -> Next(state)
                    !state.hasChoice -> Next(state)
                    state.useLocation -> Next(state, commands = listOf(CityCommand.SaveCity(null)))
                    SuggestedCities.any { it.equals(city, ignoreCase = true) } ->
                        Next(state, commands = listOf(CityCommand.SaveCity(city)))
                    // A misspelled default city would show an error on every start
                    else -> Next(
                        state.copy(check = CityCheck.CHECKING),
                        commands = listOf(CityCommand.CheckCity(city)),
                    )
                }
            }

            CityUIEvent.OnDismiss -> Next(
                state.copy(text = "", useLocation = true, locationDenied = false, check = CityCheck.NONE),
                commands = listOf(CityCommand.LoadSavedCity),
            )

            is CityUIEvent.SavedCityLoaded -> {
                val untouched = state.useLocation && state.text.isEmpty()
                val loaded = state.copy(savedCity = event.city)
                Next(if (untouched && event.city != null) loaded.withCity(event.city) else loaded)
            }

            is CityUIEvent.CityDetected ->
                if (!state.hasLocationPermission) Next(state)
                else Next(state.copy(detecting = false, detectedCity = event.city ?: state.detectedCity))

            is CityUIEvent.CityChecked -> when {
                // The text changed in the meantime
                state.check != CityCheck.CHECKING || state.text.trim() != event.city -> Next(state)
                event.found -> Next(
                    state.copy(check = CityCheck.NONE),
                    commands = listOf(CityCommand.SaveCity(event.city)),
                )
                else -> Next(
                    state.copy(check = CityCheck.NOT_FOUND),
                    commands = listOf(CityCommand.Track(CityAnalyticsEvent.NotFound)),
                )
            }

            is CityUIEvent.Saved -> {
                val type = if (event.city == null) CityAnalyticsEvent.Type.LOCATION else CityAnalyticsEvent.Type.CITY
                Next(
                    state.copy(savedCity = event.city),
                    effects = listOf(CityUIEffect.Saved),
                    commands = listOf(CityCommand.Track(CityAnalyticsEvent.Chosen(type))),
                )
            }
        }

    private fun CityUIState.withCity(city: String) =
        copy(text = city, useLocation = false, locationDenied = false, check = CityCheck.NONE)
}
