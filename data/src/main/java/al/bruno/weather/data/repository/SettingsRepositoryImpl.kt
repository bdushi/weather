package al.bruno.weather.data.repository

import al.bruno.domain.weather.model.Coordinates
import al.bruno.domain.weather.model.DefaultCity
import al.bruno.domain.weather.model.WeatherModel
import al.bruno.domain.weather.repository.SettingsRepository
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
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

    override val defaultCity: Flow<DefaultCity?> =
        dataStore.data.map { it.defaultCity() }.distinctUntilChanged()

    override suspend fun getDefaultCity(): DefaultCity? = dataStore.fetchCurrentData().defaultCity()

    override suspend fun setDefaultCity(city: DefaultCity?) {
        dataStore.edit {
            it.putOrRemove(DEFAULT_CITY, city?.name)
            it.putOrRemove(DEFAULT_CITY_LAT, city?.coordinates?.lat)
            it.putOrRemove(DEFAULT_CITY_LON, city?.coordinates?.lon)
        }
    }

    override val weatherModel: Flow<WeatherModel> =
        dataStore.data.map { WeatherModel.of(it[WEATHER_MODEL]) }.distinctUntilChanged()

    override suspend fun setWeatherModel(model: WeatherModel) {
        dataStore.edit { it[WEATHER_MODEL] = model.code }
    }

    private fun Preferences.defaultCity(): DefaultCity? {
        val name = this[DEFAULT_CITY] ?: return null
        val lat = this[DEFAULT_CITY_LAT]
        val lon = this[DEFAULT_CITY_LON]
        return DefaultCity(name, if (lat != null && lon != null) Coordinates(lon = lon, lat = lat) else null)
    }

    private fun <T> MutablePreferences.putOrRemove(key: Preferences.Key<T>, value: T?) {
        if (value == null) remove(key) else this[key] = value
    }

    private companion object {
        val DEFAULT_CITY = stringPreferencesKey("default_city")
        val DEFAULT_CITY_LAT = doublePreferencesKey("default_city_lat")
        val DEFAULT_CITY_LON = doublePreferencesKey("default_city_lon")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val WEATHER_MODEL = stringPreferencesKey("weather_model")
        val LARGE_TEMPERATURE = booleanPreferencesKey("large_temperature")
    }
}
