package al.bruno.weather.core.location

import al.bruno.domain.weather.location.LocationProvider
import al.bruno.domain.weather.model.Coordinates
import android.annotation.SuppressLint
import android.location.Location
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.suspendCancellableCoroutine
import org.koin.core.annotation.Single
import kotlin.coroutines.resume

/**
 * [LocationProvider] on Google Play services.
 *
 * - [freshLocation]: For a phone without a recent location, e.g. right after location was turned on.
 */
@Single(createdAtStart = false, binds = [LocationProvider::class])
class FusedLocationProvider(private val client: FusedLocationProviderClient) : LocationProvider {

    // Without the permission there is simply no location
    @SuppressLint("MissingPermission")
    override suspend fun currentLocation(): Coordinates? = try {
        val location = client.lastLocation.resultOrNull() ?: freshLocation()
        location?.let { Coordinates(lon = it.longitude, lat = it.latitude) }
    } catch (_: SecurityException) {
        null
    }

    @SuppressLint("MissingPermission")
    private suspend fun freshLocation(): Location? {
        val request = CurrentLocationRequest.Builder()
            .setPriority(Priority.PRIORITY_BALANCED_POWER_ACCURACY)
            .setDurationMillis(TIMEOUT_MS)
            .build()
        val cancellation = CancellationTokenSource()
        return client.getCurrentLocation(request, cancellation.token).resultOrNull(onCancel = cancellation::cancel)
    }

    private companion object {
        const val TIMEOUT_MS = 10_000L
    }
}

private suspend fun <T> Task<T>.resultOrNull(onCancel: () -> Unit = {}): T? =
    suspendCancellableCoroutine { continuation ->
        addOnCompleteListener { task ->
            if (continuation.isActive) continuation.resume(if (task.isSuccessful) task.result else null)
        }
        continuation.invokeOnCancellation { onCancel() }
    }
