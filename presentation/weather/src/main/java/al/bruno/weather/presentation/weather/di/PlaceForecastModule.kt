package al.bruno.weather.presentation.weather.di

import kotlinx.serialization.json.Json
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module
import org.koin.core.annotation.Named
import org.koin.core.annotation.Single

/** The format of the forecasts that come with the assistant's answers. */
@Named
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.VALUE_PARAMETER)
annotation class PlaceForecastFormat

/** [placeForecastJson] ignores what a newer server may add. */
@Module
@Configuration
class PlaceForecastModule {
    @Single(createdAtStart = false)
    @PlaceForecastFormat
    fun placeForecastJson(): Json = Json {
        ignoreUnknownKeys = true
        decodeEnumsCaseInsensitive = true
    }
}
