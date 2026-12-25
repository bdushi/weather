package al.bruno.assistant.domain.usecase

import al.bruno.assistant.domain.repository.AssistantRepository
import org.koin.core.annotation.Single

@Single(createdAtStart = false)
class ObserveAssistantConsentUseCase(private val repository: AssistantRepository) {
    operator fun invoke() = repository.consent
}
