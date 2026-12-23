package al.bruno.domain.weather.repository

import kotlinx.coroutines.flow.Flow

/** The user's choices, kept between app starts. */
interface SettingsRepository {
    /** True for the very large temperature, false for the compact one. */
    val largeTemperature: Flow<Boolean>
    suspend fun setLargeTemperature(large: Boolean)

    /** True once the onboarding has been finished. */
    suspend fun isOnboardingDone(): Boolean
    suspend fun setOnboardingDone()

    /** The city the app opens with, or null for the current location. */
    val defaultCity: Flow<String?>
    /** The current value of [defaultCity], for reading it once. */
    suspend fun getDefaultCity(): String?
    suspend fun setDefaultCity(city: String?)
}
