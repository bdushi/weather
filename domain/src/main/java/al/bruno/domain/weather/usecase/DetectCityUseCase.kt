package al.bruno.domain.weather.usecase

import al.bruno.domain.weather.model.Coord
import al.bruno.domain.weather.model.Result
import al.bruno.domain.weather.repository.LocationRepository
import al.bruno.domain.weather.repository.WeatherRepository
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/** The name of the city at the current location, or null when it can't be found out. */
class DetectCityUseCase(
    private val locationRepository: LocationRepository,
    private val weatherRepository: WeatherRepository,
) {
    suspend operator fun invoke(): String? {
        val coord = suspendCancellableCoroutine<Coord?> { continuation ->
            locationRepository.fetchLocation { if (continuation.isActive) continuation.resume(it) }
        } ?: return null
        val weather = weatherRepository.weather(mapOf("lat" to coord.lat.toString(), "lon" to coord.lon.toString()))
        return (weather as? Result.Success)?.data?.name?.takeIf { it.isNotBlank() }
    }
}
