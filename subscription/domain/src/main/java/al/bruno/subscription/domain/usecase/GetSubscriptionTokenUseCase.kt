package al.bruno.subscription.domain.usecase

import al.bruno.subscription.domain.model.Subscription
import al.bruno.subscription.domain.repository.SubscriptionRepository
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.withTimeoutOrNull
import org.koin.core.annotation.Single

/** What proves the subscription to the server, or null without one. Doesn't wait long for a store that doesn't answer. */
@Single(createdAtStart = false)
class GetSubscriptionTokenUseCase(private val repository: SubscriptionRepository) {
    suspend operator fun invoke(): String? {
        if (repository.subscription.value == Subscription.Loading) withTimeoutOrNull(PATIENCE) { repository.refresh() }
        return (repository.subscription.value as? Subscription.Active)?.token
    }

    private companion object {
        val PATIENCE = 3.seconds
    }
}
