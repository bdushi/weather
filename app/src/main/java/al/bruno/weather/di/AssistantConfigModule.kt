package al.bruno.weather.di

import al.bruno.assistant.AssistantConfig
import al.bruno.weather.BuildConfig
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
@Configuration
class AssistantConfigModule {
    @Single(createdAtStart = false)
    fun assistantConfig(): AssistantConfig = AssistantConfig(app = "weather", url = BuildConfig.ASSISTANT_URL)
}
