package al.bruno.domain.weather.usecase

import al.bruno.domain.weather.repository.SettingsRepository

class SetLargeTemperatureUseCase(private val settingsRepository: SettingsRepository) {
    suspend operator fun invoke(large: Boolean) = settingsRepository.setLargeTemperature(large)
}
