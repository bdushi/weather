package al.bruno.subscription.domain.usecase

import al.bruno.subscription.domain.model.SubscriptionPeriod
import al.bruno.subscription.domain.repository.SubscriptionRepository
import org.koin.core.annotation.Single

@Single(createdAtStart = false)
class BuySubscriptionUseCase(private val repository: SubscriptionRepository) {
    suspend operator fun invoke(period: SubscriptionPeriod) = repository.buy(period)
}
