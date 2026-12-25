package al.bruno.weather.presentation.settings.model

import al.bruno.domain.weather.model.WeatherModel
import al.bruno.domain.weather.usecase.ObserveWeatherModelUseCase
import al.bruno.domain.weather.usecase.SetWeatherModelUseCase
import al.bruno.weather.core.analytics.Analytics
import al.bruno.weather.core.analytics.invoke
import al.bruno.weather.core.common.orElse
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

/**
 * Where the weather comes from.
 *
 * @property selected Null until it is read.
 */
@KoinViewModel
class WeatherModelViewModel(
    observeWeatherModel: ObserveWeatherModelUseCase,
    private val setWeatherModel: SetWeatherModelUseCase,
    private val analytics: Analytics,
) : ViewModel() {

    val selected: StateFlow<WeatherModel?> = observeWeatherModel()
        .catch { emit(WeatherModel.DEFAULT) }
        .stateIn(scope = viewModelScope, started = SharingStarted.Eagerly, initialValue = null)

    fun select(model: WeatherModel) {
        if (model == selected.value) return
        analytics(WeatherModelChanged(model))
        viewModelScope.launch { orElse(Unit) { setWeatherModel(model) } }
    }
}
