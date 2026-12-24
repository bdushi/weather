package al.bruno.domain.weather.usecase

import al.bruno.domain.weather.model.DefaultCity
import al.bruno.domain.weather.repository.SettingsRepository

class SetDefaultCityUseCase(private val settingsRepository: SettingsRepository) {
    suspend operator fun invoke(city: DefaultCity?) = settingsRepository.setDefaultCity(city)
}
