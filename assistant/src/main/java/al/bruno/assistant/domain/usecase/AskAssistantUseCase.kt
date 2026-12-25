package al.bruno.assistant.domain.usecase

import al.bruno.assistant.domain.model.AssistantQuestion
import al.bruno.assistant.domain.repository.AssistantRepository
import org.koin.core.annotation.Single

@Single(createdAtStart = false)
internal class AskAssistantUseCase(private val repository: AssistantRepository) {
    operator fun invoke(question: AssistantQuestion) = repository.ask(question)
}
