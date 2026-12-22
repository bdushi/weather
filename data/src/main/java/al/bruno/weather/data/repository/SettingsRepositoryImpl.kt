package al.bruno.weather.data.repository

import al.bruno.domain.weather.repository.SettingsRepository
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Single

@Single(createdAtStart = false, binds = [SettingsRepository::class])
class SettingsRepositoryImpl(private val dataStore: DataStore<Preferences>) : SettingsRepository {

    override val largeTemperature: Flow<Boolean> =
        dataStore.data.map { it[LARGE_TEMPERATURE] ?: true }.distinctUntilChanged()

    override suspend fun setLargeTemperature(large: Boolean) {
        dataStore.edit { it[LARGE_TEMPERATURE] = large }
    }

    private companion object {
        val LARGE_TEMPERATURE = booleanPreferencesKey("large_temperature")
    }
}
