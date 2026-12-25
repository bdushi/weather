package al.bruno.assistant.domain.usecase

import al.bruno.assistant.domain.repository.AssistantRepository
import org.koin.core.annotation.Single

@Single(createdAtStart = false)
internal class HasAssistantConsentUseCase(private val repository: AssistantRepository) {
    suspend operator fun invoke() = repository.hasConsent()
}
