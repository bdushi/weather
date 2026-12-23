package al.bruno.domain.weather.usecase

import al.bruno.domain.weather.repository.SettingsRepository

class SetDefaultCityUseCase(private val settingsRepository: SettingsRepository) {
    suspend operator fun invoke(city: String?) = settingsRepository.setDefaultCity(city)
}
