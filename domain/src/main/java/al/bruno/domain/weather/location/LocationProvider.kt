package al.bruno.domain.weather.location

import al.bruno.domain.weather.model.Coord

/** Where the phone is right now. */
interface LocationProvider {
    /** Null when there is no location: no permission, turned off, or not found in time. */
    suspend fun currentLocation(): Coord?
}
