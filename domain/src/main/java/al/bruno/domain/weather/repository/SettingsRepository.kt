package al.bruno.domain.weather.repository

import kotlinx.coroutines.flow.Flow

/** The user's display choices, kept between app starts. */
interface SettingsRepository {
    /** True for the very large temperature, false for the compact one. */
    val largeTemperature: Flow<Boolean>
    suspend fun setLargeTemperature(large: Boolean)
}
