package al.bruno.subscription.domain.usecase

import al.bruno.subscription.domain.repository.SubscriptionRepository
import org.koin.core.annotation.Single

@Single(createdAtStart = false)
class ObserveSubscriptionUseCase(private val repository: SubscriptionRepository) {
    operator fun invoke() = repository.subscription
}
