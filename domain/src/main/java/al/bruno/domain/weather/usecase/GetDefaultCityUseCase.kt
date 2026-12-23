package al.bruno.domain.weather.usecase

import al.bruno.domain.weather.repository.SettingsRepository

class GetDefaultCityUseCase(private val settingsRepository: SettingsRepository) {
    operator fun invoke() = settingsRepository.defaultCity
}
