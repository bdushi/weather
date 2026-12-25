package al.bruno.weather.data.di

import org.koin.core.annotation.Named

/** The client of our own server, for cities and their weather. */
@Named
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.VALUE_PARAMETER)
annotation class WeatherServer

/** The client for the city suggestions. */
@Named
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.VALUE_PARAMETER)
annotation class OpenMeteo
