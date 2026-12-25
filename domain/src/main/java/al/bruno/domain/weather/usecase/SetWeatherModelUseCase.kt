package al.bruno.domain.weather.usecase

import al.bruno.domain.weather.model.WeatherModel
import al.bruno.domain.weather.repository.SettingsRepository

class SetWeatherModelUseCase(private val settingsRepository: SettingsRepository) {
    suspend operator fun invoke(model: WeatherModel) = settingsRepository.setWeatherModel(model)
}
