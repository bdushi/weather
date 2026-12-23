package al.bruno.domain.weather.repository

import al.bruno.domain.weather.model.Coord

interface LocationRepository {
    var isMyLocationEnabled: Boolean
    /** Calls back once, with null when there is no location: no permission, turned off, or not found. */
    fun fetchLocation(onLocationUpdate: (Coord?) -> Unit)
    fun getLocation(): Coord
}