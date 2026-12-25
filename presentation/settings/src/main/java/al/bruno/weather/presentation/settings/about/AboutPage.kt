package al.bruno.weather.presentation.settings.about

import al.bruno.weather.core.common.android.openSafely
import al.bruno.weather.presentation.settings.R
import al.bruno.weather.presentation.settings.SettingsRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.pm.PackageInfoCompat

/** Who the weather and the cities come from, as their license requires, and the version of the app at the bottom. */
@Composable
internal fun AboutPage(version: AppVersion) {
    val uriHandler = LocalUriHandler.current
    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Text(
                text = stringResource(R.string.data_credit),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp).semantics { heading() },
            )
            Credits.forEach { (name, url) ->
                SettingsRow(onClick = { uriHandler.openSafely(url) }) {
                    Text(text = name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                }
            }
        }
        Text(
            text = stringResource(R.string.version, version.name, version.build),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
        )
    }
}

/** The license is the one of the names before it. OpenWeather has its own: it finds the cities, and the icons are from it. */
private val Credits = listOf(
    "Open-Meteo" to "https://open-meteo.com",
    "GeoNames" to "https://www.geonames.org",
    "CC BY 4.0" to "https://creativecommons.org/licenses/by/4.0/",
    "OpenWeather" to "https://openweathermap.org",
)

internal data class AppVersion(val name: String, val build: Long)

/** Read from the installed app, as this module has no version of its own. */
@Composable
internal fun rememberAppVersion(): AppVersion {
    val context = LocalContext.current
    return remember(context) {
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        AppVersion(name = info.versionName.orEmpty(), build = PackageInfoCompat.getLongVersionCode(info))
    }
}
