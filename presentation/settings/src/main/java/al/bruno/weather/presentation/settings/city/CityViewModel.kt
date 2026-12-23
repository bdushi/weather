package al.bruno.weather.presentation.settings.city

import al.bruno.domain.weather.model.Result
import al.bruno.domain.weather.usecase.DetectCityUseCase
import al.bruno.domain.weather.usecase.GetDefaultCityUseCase
import al.bruno.domain.weather.usecase.GetWeatherUseCase
import al.bruno.domain.weather.usecase.SetDefaultCityUseCase
import al.bruno.weather.core.analytics.Analytics
import al.bruno.weather.core.analytics.invoke
import al.bruno.weather.core.viewmodel.MviViewModel
import al.bruno.weather.presentation.settings.BuildConfig
import kotlinx.coroutines.CancellationException
import org.koin.core.annotation.KoinViewModel

/** Executor for the city selection. Every decision lives in [CityReducer]. */
@KoinViewModel
class CityViewModel(
    private val getDefaultCityUseCase: GetDefaultCityUseCase,
    private val setDefaultCityUseCase: SetDefaultCityUseCase,
    private val detectCityUseCase: DetectCityUseCase,
    private val getWeatherUseCase: GetWeatherUseCase,
    private val analytics: Analytics,
) : MviViewModel<CityUIState, CityUIEvent, CityUIEffect, CityCommand>(
    initialState = CityUIState(),
    reducer = CityReducer,
    debugChecks = BuildConfig.DEBUG,
) {

    init {
        sendEvent(CityUIEvent.Started)
    }

    override fun execute(command: CityCommand) {
        when (command) {
            is CityCommand.Track -> analytics(command.event)

            CityCommand.LoadSavedCity -> launchUnique(CityCommand.LoadSavedCity) {
                sendEvent(CityUIEvent.SavedCityLoaded(orElse(null) { getDefaultCityUseCase() }))
            }

            CityCommand.DetectCity -> launchUnique(CityCommand.DetectCity) {
                sendEvent(CityUIEvent.CityDetected(orElse(null) { detectCityUseCase() }))
            }

            is CityCommand.CheckCity -> launchUnique(CHECK_CITY) {
                val found = orElse(false) { getWeatherUseCase(mapOf("q" to command.city)) is Result.Success }
                sendEvent(CityUIEvent.CityChecked(command.city, found))
            }

            is CityCommand.SaveCity -> launchUnique(SAVE_CITY) {
                // Not critical if it fails: the app then opens with the previous choice.
                orElse(Unit) { setDefaultCityUseCase(command.city) }
                sendEvent(CityUIEvent.Saved(command.city))
            }
        }
    }

    private suspend fun <T> orElse(fallback: T, block: suspend () -> T): T = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        fallback
    }

    private companion object {
        const val CHECK_CITY = "checkCity"
        const val SAVE_CITY = "saveCity"
    }
}
