package al.bruno.domain.weather.usecase

import al.bruno.domain.weather.location.LocationProvider
import al.bruno.domain.weather.model.Result
import al.bruno.domain.weather.repository.WeatherRepository

/** The name of the city at the current location, or null when it can't be found out. */
class DetectCityUseCase(
    private val locationProvider: LocationProvider,
    private val weatherRepository: WeatherRepository,
) {
    suspend operator fun invoke(): String? {
        val coordinates = locationProvider.currentLocation() ?: return null
        val name = weatherRepository.cityName(mapOf("lat" to coordinates.lat.toString(), "lon" to coordinates.lon.toString()))
        return (name as? Result.Success)?.data?.takeIf { it.isNotBlank() }
    }
}
