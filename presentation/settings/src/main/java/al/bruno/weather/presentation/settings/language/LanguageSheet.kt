package al.bruno.weather.presentation.settings.language

import al.bruno.domain.weather.language.AppLanguage
import al.bruno.weather.presentation.settings.R
import al.bruno.weather.presentation.ui.preview.WeatherPreviewTheme
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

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

/** Language selection. Closes first, as a new language recreates the screen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LanguageSheet(
    selected: AppLanguage?,
    onSelect: (AppLanguage?) -> Unit,
    onDismiss: () -> Unit,
) {
    // Opens fully, without a half-open step
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    val scope = rememberCoroutineScope()
    fun close(then: () -> Unit = {}) {
        scope.launch {
            sheetState.hide()
            onDismiss()
            then()
        }
    }
    // Only the cards inside are visible, as if they float above the screen
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        dragHandle = null,
    ) {
        LanguageCards(
            selected = selected,
            onSelect = { language -> close { onSelect(language) } },
            onCancel = { close() },
        )
    }
}

@Composable
private fun LanguageCards(
    selected: AppLanguage?,
    onSelect: (AppLanguage?) -> Unit,
    onCancel: () -> Unit,
) {
    val card = MaterialTheme.colorScheme.surfaceContainerLow
    val shape = MaterialTheme.shapes.medium
    Column(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Scrolls on small screens, with Cancel always in view
        Surface(modifier = Modifier.weight(1f, fill = false), color = card, shape = shape) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()).selectableGroup()) {
                SheetRow(stringResource(R.string.choose_language), Modifier.semantics { heading() })
                (listOf(null) + AppLanguage.entries).forEach { language ->
                    val isSelected = language == selected
                    HorizontalDivider()
                    SheetRow(
                        text = stringResource(language.label),
                        color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (isSelected) FontWeight.Bold else null,
                        modifier = Modifier.selectable(isSelected, role = Role.RadioButton) { onSelect(language) },
                    )
                }
            }
        }
        Surface(onClick = onCancel, color = card, shape = shape) { SheetRow(stringResource(R.string.cancel)) }
    }
}

@Composable
private fun SheetRow(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface,
    fontWeight: FontWeight? = null,
) {
    Box(
        modifier = modifier.fillMaxWidth().heightIn(min = 52.dp).padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = color, fontWeight = fontWeight, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
    }
}

@PreviewLightDark
@Composable
private fun LanguageCardsPreview() {
    WeatherPreviewTheme {
        Box(Modifier.background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.32f)).padding(top = 16.dp)) {
            LanguageCards(selected = AppLanguage.ALBANIAN, onSelect = {}, onCancel = {})
        }
    }
}
