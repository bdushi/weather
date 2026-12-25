package al.bruno.assistant.data.di

import al.bruno.assistant.AssistantConfig
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import kotlinx.serialization.json.Json
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

/**
 * Everything of the assistant except its [AssistantConfig], which the app provides.
 *
 * - [assistantJson]: Ignores what a newer server may add.
 * - [assistantClient]: Knows the address of the server. Has no logging, as it would hold back the answer until it is complete.
 */
@Module
@ComponentScan("al.bruno.assistant")
@Configuration
class AssistantModule {
    @Single(createdAtStart = false)
    @Assistant
    fun assistantJson(): Json = Json { ignoreUnknownKeys = true }

    @Single(createdAtStart = false)
    @Assistant
    fun assistantClient(config: AssistantConfig, @Assistant json: Json): HttpClient = HttpClient(CIO) {
        engine { requestTimeout = 60_000 }
        assistantServer(config.url, json)
    }

    @Single(createdAtStart = false)
    @Assistant
    fun assistantStore(context: Context): DataStore<Preferences> =
        PreferenceDataStoreFactory.create { context.preferencesDataStoreFile("assistant") }
}
