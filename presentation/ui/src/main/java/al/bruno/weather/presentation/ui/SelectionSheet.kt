package al.bruno.weather.presentation.ui

import al.bruno.presentation.ui.R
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
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/**
 * One choice out of a few, as cards that float above the screen. Opens fully, without a half-open step.
 *
 * @param text What to know before choosing, below the title.
 * @param onSelect Called once the sheet has closed, as a new language or theme recreates the screen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> SelectionSheet(
    title: String,
    options: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
    text: String? = null,
) {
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
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        dragHandle = null,
    ) {
        SelectionCards(
            title = title,
            options = options,
            selected = selected,
            label = label,
            onSelect = { option -> close { onSelect(option) } },
            onCancel = { close() },
            text = text,
        )
    }
}

/**
 * The content of [SelectionSheet]. The options scroll on small screens, with Cancel always in view.
 *
 * @param selected Stands out from the others. When it is none of the [options], they all look the same.
 */
@Composable
fun <T> SelectionCards(
    title: String,
    options: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
    onCancel: () -> Unit,
    text: String? = null,
) {
    val card = MaterialTheme.colorScheme.surfaceContainerLow
    val shape = MaterialTheme.shapes.medium
    Column(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Surface(modifier = Modifier.weight(1f, fill = false), color = card, shape = shape) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()).selectableGroup()) {
                SheetRow(title, Modifier.semantics { heading() })
                if (text != null) {
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    )
                }
                val hasChoice = selected in options
                options.forEach { option ->
                    val isSelected = option == selected
                    HorizontalDivider()
                    SheetRow(
                        text = label(option),
                        color = if (isSelected || !hasChoice) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (isSelected) FontWeight.Bold else null,
                        modifier = Modifier.selectable(isSelected, role = Role.RadioButton) { onSelect(option) },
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
