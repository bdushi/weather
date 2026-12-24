package al.bruno.weather.presentation.settings.city

import al.bruno.domain.weather.usecase.GetCitySuggestionsUseCase
import al.bruno.weather.core.viewmodel.Next
import al.bruno.weather.core.viewmodel.Reducer

/**
 * The city selection's complete behavior. Pure: no I/O, no coroutines.
 *
 * An unchanged city is not saved again: looking it up by its name could find another place.
 */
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

            is CityUIEvent.OnTextChange -> {
                val typed = state.withCity(event.text).copy(suggestedCity = state.suggestedCity)
                if (event.text.trim().length < GetCitySuggestionsUseCase.MIN_TEXT_LENGTH) Next(typed.copy(suggestedCity = null))
                else Next(typed, commands = listOf(CityCommand.SuggestCities(event.text)))
            }

            is CityUIEvent.CitiesSuggested ->
                if (state.useLocation || state.text != event.text) Next(state)
                else Next(state.copy(suggestedCity = event.cities.firstOrNull { it.name.restAfter(event.text) != null }))

            is CityUIEvent.OnCityPicked -> Next(state.withCity(event.city))
            CityUIEvent.OnUseLocation -> {
                val next = state.withLocation()
                // Not found before: try again
                if (state.hasLocationPermission && state.detectedCity == null && !state.detecting)
                    Next(next.copy(detecting = true), commands = listOf(CityCommand.DetectCity))
                else Next(next)
            }

            CityUIEvent.OnSave -> {
                val city = state.text.trim()
                val offered = state.offeredCity
                when {
                    state.check == CityCheck.CHECKING -> Next(state)
                    !state.hasChoice -> Next(state)
                    state.useLocation -> Next(state, commands = listOf(CityCommand.SaveCity(null)))
                    city == state.savedCity -> Next(state, effects = listOf(CityUIEffect.Saved))
                    offered != null -> Next(
                        state.withCity(offered.name),
                        commands = listOf(CityCommand.SaveCity(offered.name, offered.coordinates)),
                    )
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
                state.withLocation(),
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
        copy(text = city, useLocation = false, locationDenied = false, check = CityCheck.NONE, suggestedCity = null)

    private fun CityUIState.withLocation() = withCity("").copy(useLocation = true)
}
