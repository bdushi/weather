package al.bruno.assistant.domain.usecase

import al.bruno.assistant.domain.repository.AssistantRepository
import org.koin.core.annotation.Single

@Single(createdAtStart = false)
internal class GiveAssistantConsentUseCase(private val repository: AssistantRepository) {
    suspend operator fun invoke() = repository.giveConsent()
}
