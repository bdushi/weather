package al.bruno.weather.data

import al.bruno.weather.data.repository.SettingsRepositoryImpl
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class SettingsRepositoryTest {

    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun `large temperature is the default and the choice is saved`() = runTest {
        val dataStore = PreferenceDataStoreFactory.create(scope = backgroundScope) {
            File(folder.root, "settings.preferences_pb")
        }
        val repository = SettingsRepositoryImpl(dataStore)
        assertEquals(true, repository.largeTemperature.first())

        repository.setLargeTemperature(false)

        assertEquals(false, repository.largeTemperature.first())
        assertEquals(false, SettingsRepositoryImpl(dataStore).largeTemperature.first())
    }
}
