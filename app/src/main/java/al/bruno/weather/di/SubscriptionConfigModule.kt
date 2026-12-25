package al.bruno.weather.di

import al.bruno.assistant.domain.repository.AssistantPass
import al.bruno.subscription.data.Shop
import al.bruno.subscription.data.SubscriptionConfig
import al.bruno.subscription.domain.usecase.GetSubscriptionTokenUseCase
import al.bruno.weather.BuildConfig
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

/** Connects the subscription to the assistant, which don't know each other. */
@Module
@Configuration
class SubscriptionConfigModule {
    @Single(createdAtStart = false)
    fun subscriptionConfig(): SubscriptionConfig = SubscriptionConfig(
        app = "weather",
        url = BuildConfig.SERVER_URL,
        product = "assistant",
        shop = Shop.valueOf(BuildConfig.SHOP),
    )

    @Single(createdAtStart = false)
    fun assistantPass(getToken: GetSubscriptionTokenUseCase): AssistantPass = AssistantPass { getToken() }
}
