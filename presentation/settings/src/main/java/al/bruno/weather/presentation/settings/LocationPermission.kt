package al.bruno.weather.presentation.settings

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect

private val LocationPermissions =
    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)

/** @property request asks the user; the answer goes to the `onAnswer` of [rememberLocationPermission]. */
class LocationPermission(val granted: Boolean, val request: () -> Unit)

/** The location permission, kept up to date when it is changed in the phone's settings. */
@Composable
fun rememberLocationPermission(onAnswer: (granted: Boolean) -> Unit): LocationPermission {
    val context = LocalContext.current
    val currentOnAnswer by rememberUpdatedState(onAnswer)
    var granted by remember { mutableStateOf(context.hasLocationPermission()) }
    LifecycleResumeEffect(context) {
        granted = context.hasLocationPermission()
        onPauseOrDispose {}
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        granted = context.hasLocationPermission()
        currentOnAnswer(granted)
    }
    return LocationPermission(granted) { launcher.launch(LocationPermissions) }
}

private fun Context.hasLocationPermission() = LocationPermissions.any {
    ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
}
