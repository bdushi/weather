package al.bruno.domain.weather.usecase

import al.bruno.domain.weather.repository.SettingsRepository

class GetDefaultCityUseCase(private val settingsRepository: SettingsRepository) {
    suspend operator fun invoke(): String? = settingsRepository.getDefaultCity()
}
