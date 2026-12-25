package al.bruno.weather.data.di

import org.koin.core.annotation.Named

/** The client that finds cities, by their name or their place. */
@Named
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.VALUE_PARAMETER)
annotation class OpenWeather

/** The client for the city suggestions. */
@Named
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.VALUE_PARAMETER)
annotation class OpenMeteo

/** The client for the weather and the forecast. */
@Named
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.VALUE_PARAMETER)
annotation class OpenMeteoForecast
