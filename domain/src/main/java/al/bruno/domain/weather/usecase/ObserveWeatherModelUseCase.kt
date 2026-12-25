package al.bruno.domain.weather.usecase

import al.bruno.domain.weather.repository.SettingsRepository

class ObserveWeatherModelUseCase(private val settingsRepository: SettingsRepository) {
    operator fun invoke() = settingsRepository.weatherModel
}
