package al.bruno.weather.presentation.settings.city

import al.bruno.domain.weather.model.DefaultCity
import al.bruno.domain.weather.model.Result
import al.bruno.domain.weather.usecase.DetectCityUseCase
import al.bruno.domain.weather.usecase.GetCitySuggestionsUseCase
import al.bruno.domain.weather.usecase.GetDefaultCityUseCase
import al.bruno.domain.weather.usecase.GetCityNameUseCase
import al.bruno.domain.weather.usecase.SetDefaultCityUseCase
import al.bruno.weather.core.analytics.Analytics
import al.bruno.weather.core.analytics.invoke
import al.bruno.weather.core.common.orElse
import al.bruno.weather.core.viewmodel.MviViewModel
import al.bruno.weather.presentation.settings.BuildConfig
import kotlinx.coroutines.delay
import org.koin.core.annotation.KoinViewModel

/**
 * Executor for the city selection. Every decision lives in [CityReducer].
 *
 * Suggestions wait for a pause in the typing, as the next letter cancels the previous command. Without them there is
 * no hint, and a city can be typed in full as usual.
 */
@KoinViewModel
class CityViewModel(
    private val getDefaultCityUseCase: GetDefaultCityUseCase,
    private val setDefaultCityUseCase: SetDefaultCityUseCase,
    private val detectCityUseCase: DetectCityUseCase,
    private val getCityNameUseCase: GetCityNameUseCase,
    private val getCitySuggestionsUseCase: GetCitySuggestionsUseCase,
    private val analytics: Analytics,
) : MviViewModel<CityUIState, CityUIEvent, CityUIEffect, CityCommand>(
    initialState = CityUIState(),
    reducer = CityReducer,
    debugChecks = BuildConfig.DEBUG,
) {

    init {
        sendEvent(CityUIEvent.Started)
    }

    override suspend fun execute(command: CityCommand) {
        when (command) {
            is CityCommand.Track -> analytics(command.event)

            CityCommand.LoadSavedCity -> {
                sendEvent(CityUIEvent.SavedCityLoaded(orElse(null) { getDefaultCityUseCase()?.name }))
            }

            CityCommand.DetectCity -> {
                sendEvent(CityUIEvent.CityDetected(orElse(null) { detectCityUseCase() }))
            }

            is CityCommand.SuggestCities -> {
                delay(SUGGESTION_DELAY_MS)
                val cities = orElse(emptyList()) { getCitySuggestionsUseCase(command.text.trim()) }
                sendEvent(CityUIEvent.CitiesSuggested(command.text, cities))
            }

            is CityCommand.CheckCity -> {
                val found = orElse(false) { getCityNameUseCase(mapOf("q" to command.city)) is Result.Success }
                sendEvent(CityUIEvent.CityChecked(command.city, found))
            }

            is CityCommand.SaveCity -> {
                // Not critical if it fails: the app then opens with the previous choice.
                orElse(Unit) { setDefaultCityUseCase(command.city?.let { DefaultCity(it, command.coordinates) }) }
                sendEvent(CityUIEvent.Saved(command.city))
            }
        }
    }

    private companion object {
        const val SUGGESTION_DELAY_MS = 300L
    }
}
