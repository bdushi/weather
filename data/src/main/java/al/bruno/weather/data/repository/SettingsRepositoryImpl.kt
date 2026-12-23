package al.bruno.weather.data.repository

import al.bruno.domain.weather.repository.SettingsRepository
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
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

    override suspend fun isOnboardingDone(): Boolean = dataStore.fetchCurrentData()[ONBOARDING_DONE] ?: false

    override suspend fun setOnboardingDone() {
        dataStore.edit { it[ONBOARDING_DONE] = true }
    }

    override val defaultCity: Flow<String?> =
        dataStore.data.map { it[DEFAULT_CITY] }.distinctUntilChanged()

    override suspend fun getDefaultCity(): String? = dataStore.fetchCurrentData()[DEFAULT_CITY]

    override suspend fun setDefaultCity(city: String?) {
        dataStore.edit { if (city == null) it.remove(DEFAULT_CITY) else it[DEFAULT_CITY] = city }
    }

    private companion object {
        val DEFAULT_CITY = stringPreferencesKey("default_city")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val LARGE_TEMPERATURE = booleanPreferencesKey("large_temperature")
    }
}
