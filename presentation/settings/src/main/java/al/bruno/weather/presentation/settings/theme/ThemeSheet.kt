package al.bruno.weather.presentation.settings.theme

import al.bruno.domain.weather.theme.AppTheme
import al.bruno.weather.presentation.settings.R
import al.bruno.weather.presentation.settings.SelectionCards
import al.bruno.weather.presentation.settings.SelectionSheet
import al.bruno.weather.presentation.ui.preview.WeatherPreviewTheme
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp

/** The theme's name. Null follows the phone's theme. */
@get:StringRes
internal val AppTheme?.label: Int
    get() = when (this) {
        null -> R.string.phone_theme
        AppTheme.LIGHT -> R.string.theme_light
        AppTheme.DARK -> R.string.theme_dark
    }

private val Options = listOf(null) + AppTheme.entries

/** Theme selection. */
@Composable
internal fun ThemeSheet(
    selected: AppTheme?,
    onSelect: (AppTheme?) -> Unit,
    onDismiss: () -> Unit,
) {
    SelectionSheet(
        title = stringResource(R.string.choose_theme),
        options = Options,
        selected = selected,
        label = { stringResource(it.label) },
        onSelect = onSelect,
        onDismiss = onDismiss,
    )
}

@PreviewLightDark
@Composable
private fun ThemeCardsPreview() {
    WeatherPreviewTheme {
        Box(Modifier.background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.32f)).padding(top = 16.dp)) {
            SelectionCards(
                title = stringResource(R.string.choose_theme),
                options = Options,
                selected = AppTheme.DARK,
                label = { stringResource(it.label) },
                onSelect = {},
                onCancel = {},
            )
        }
    }
}
