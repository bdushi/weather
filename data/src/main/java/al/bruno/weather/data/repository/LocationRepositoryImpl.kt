package al.bruno.weather.data.repository

import al.bruno.domain.weather.model.Coord
import al.bruno.domain.weather.repository.LocationRepository
import android.annotation.SuppressLint
import android.location.Location
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Priority
import org.koin.core.annotation.Single

@Single(createdAtStart = false, binds = [LocationRepository::class])
class LocationRepositoryImpl(
    private val locationProvider: FusedLocationProviderClient
) : LocationRepository {
    override var isMyLocationEnabled: Boolean = false

    //        get() = TODO("Not yet implemented")
//        set(value) {}
    private var currentLocation = Location("default_location")
        .apply {
            this.latitude = DEFAULT_LAT
            this.longitude = DEFAULT_LNG
        }

    // Without the permission both tasks fail, which ends in onLocationUpdate(null)
    @SuppressLint("MissingPermission")
    override fun fetchLocation(onLocationUpdate: (Coord?) -> Unit) {
        fun found(location: Location) {
            currentLocation = location
            onLocationUpdate(Coord(location.longitude, location.latitude))
        }

        fun fetchCurrent() {
            // The phone has no recent location, e.g. right after location was turned on
            val request = CurrentLocationRequest.Builder()
                .setPriority(Priority.PRIORITY_BALANCED_POWER_ACCURACY)
                .setDurationMillis(CURRENT_LOCATION_TIMEOUT_MS)
                .build()
            locationProvider.getCurrentLocation(request, null)
                .addOnCompleteListener { task ->
                    val location = if (task.isSuccessful) task.result else null
                    if (location != null) found(location) else onLocationUpdate(null)
                }
        }

        locationProvider.lastLocation.addOnCompleteListener { task ->
            when {
                !task.isSuccessful -> onLocationUpdate(null)
                task.result != null -> found(task.result)
                else -> fetchCurrent()
            }
        }
    }

    override fun getLocation(): Coord = Coord(currentLocation.longitude, currentLocation.latitude)
}

const val DEFAULT_LAT = 42.4046
const val DEFAULT_LNG = 19.7681
private const val CURRENT_LOCATION_TIMEOUT_MS = 10_000L
