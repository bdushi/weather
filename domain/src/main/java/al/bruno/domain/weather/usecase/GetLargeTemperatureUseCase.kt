package al.bruno.domain.weather.usecase

import al.bruno.domain.weather.repository.SettingsRepository

class GetLargeTemperatureUseCase(private val settingsRepository: SettingsRepository) {
    operator fun invoke() = settingsRepository.largeTemperature
}
