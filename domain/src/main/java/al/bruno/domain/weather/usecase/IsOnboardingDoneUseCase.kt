package al.bruno.domain.weather.usecase

import al.bruno.domain.weather.repository.SettingsRepository

class IsOnboardingDoneUseCase(private val settingsRepository: SettingsRepository) {
    suspend operator fun invoke(): Boolean = settingsRepository.isOnboardingDone()
}
