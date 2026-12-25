package al.bruno.subscription.domain.usecase

import al.bruno.subscription.domain.repository.SubscriptionRepository
import org.koin.core.annotation.Single

@Single(createdAtStart = false)
class RefreshSubscriptionUseCase(private val repository: SubscriptionRepository) {
    suspend operator fun invoke() = repository.refresh()
}
