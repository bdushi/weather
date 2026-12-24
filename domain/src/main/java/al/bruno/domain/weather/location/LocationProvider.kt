package al.bruno.domain.weather.location

import al.bruno.domain.weather.model.Coordinates

/**
 * Where the phone is right now.
 *
 * - [currentLocation]: Null when there is no location: no permission, turned off, or not found in time.
 */
interface LocationProvider {
    suspend fun currentLocation(): Coordinates?
}
