package al.bruno.weather.di

import al.bruno.assistant.data.AssistantConfig
import al.bruno.assistant.presentation.AssistantTexts
import al.bruno.weather.BuildConfig
import al.bruno.weather.presentation.weather.R
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
@Configuration
class AssistantConfigModule {
    @Single(createdAtStart = false)
    fun assistantConfig(): AssistantConfig = AssistantConfig(app = "weather", url = BuildConfig.SERVER_URL)

    @Single(createdAtStart = false)
    fun assistantTexts(): AssistantTexts = AssistantTexts(
        sharedInfo = R.string.assistant_shared_info,
        lookupInfo = R.string.assistant_lookup_info,
        offTopic = R.string.assistant_off_topic,
    )
}
