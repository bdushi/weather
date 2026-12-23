package al.bruno.domain.weather.usecase

import al.bruno.domain.weather.repository.SettingsRepository

class SetOnboardingDoneUseCase(private val settingsRepository: SettingsRepository) {
    suspend operator fun invoke() = settingsRepository.setOnboardingDone()
}
