package al.bruno.weather.presentation.settings.language

import al.bruno.domain.weather.language.AppLanguage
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

/** The language's name in the app's current language. Null follows the phone's language. */
@get:StringRes
internal val AppLanguage?.label: Int
    get() = when (this) {
        null -> R.string.phone_language
        AppLanguage.ALBANIAN -> R.string.language_albanian
        AppLanguage.GERMAN -> R.string.language_german
        AppLanguage.ENGLISH -> R.string.language_english
        AppLanguage.SPANISH -> R.string.language_spanish
        AppLanguage.FRENCH -> R.string.language_french
        AppLanguage.ITALIAN -> R.string.language_italian
    }

private val Options = listOf(null) + AppLanguage.entries

/** Language selection. */
@Composable
internal fun LanguageSheet(
    selected: AppLanguage?,
    onSelect: (AppLanguage?) -> Unit,
    onDismiss: () -> Unit,
) {
    SelectionSheet(
        title = stringResource(R.string.choose_language),
        options = Options,
        selected = selected,
        label = { stringResource(it.label) },
        onSelect = onSelect,
        onDismiss = onDismiss,
    )
}

@PreviewLightDark
@Composable
private fun LanguageCardsPreview() {
    WeatherPreviewTheme {
        Box(Modifier.background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.32f)).padding(top = 16.dp)) {
            SelectionCards(
                title = stringResource(R.string.choose_language),
                options = Options,
                selected = AppLanguage.ALBANIAN,
                label = { stringResource(it.label) },
                onSelect = {},
                onCancel = {},
            )
        }
    }
}
