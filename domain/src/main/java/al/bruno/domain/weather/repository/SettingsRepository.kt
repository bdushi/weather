package al.bruno.domain.weather.repository

import al.bruno.domain.weather.model.DefaultCity
import kotlinx.coroutines.flow.Flow

/**
 * The user's choices, kept between app starts.
 *
 * - [isOnboardingDone]: True once the onboarding has been finished.
 * - [getDefaultCity]: The current value of [defaultCity], for reading it once.
 *
 * @property largeTemperature True for the very large temperature, false for the compact one.
 * @property defaultCity The city the app opens with, or null for the current location.
 */
interface SettingsRepository {
    val largeTemperature: Flow<Boolean>
    suspend fun setLargeTemperature(large: Boolean)

    suspend fun isOnboardingDone(): Boolean
    suspend fun setOnboardingDone()

    val defaultCity: Flow<DefaultCity?>
    suspend fun getDefaultCity(): DefaultCity?
    suspend fun setDefaultCity(city: DefaultCity?)
}
