package al.bruno.weather.presentation.settings.assistant

import al.bruno.assistant.presentation.R as AssistantR
import al.bruno.assistant.domain.model.AssistantConsent
import al.bruno.assistant.presentation.assistantNotice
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

/** On or off. Undecided is off too, as nothing is sent before the user agrees. */
@get:StringRes
internal val AssistantConsent.label: Int
    get() = if (this == AssistantConsent.AGREED) R.string.assistant_on else R.string.assistant_off

private val Options = listOf(AssistantConsent.AGREED, AssistantConsent.REFUSED)

/** Turns the assistant on or off, with what the user agrees to. */
@Composable
internal fun AssistantSheet(
    selected: AssistantConsent,
    onSelect: (agreed: Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    SelectionSheet(
        title = stringResource(R.string.ai_assistant),
        text = (assistantNotice() + stringResource(AssistantR.string.assistant_sent_stays)).joinToString("\n\n"),
        options = Options,
        selected = if (selected == AssistantConsent.AGREED) AssistantConsent.AGREED else AssistantConsent.REFUSED,
        label = { stringResource(it.label) },
        onSelect = { onSelect(it == AssistantConsent.AGREED) },
        onDismiss = onDismiss,
    )
}

@PreviewLightDark
@Composable
private fun AssistantCardsPreview() {
    WeatherPreviewTheme {
        Box(Modifier.background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.32f)).padding(top = 16.dp)) {
            SelectionCards(
                title = stringResource(R.string.ai_assistant),
                text = "Answers come from OpenAI. It receives your questions, together with the city and its forecast.",
                options = Options,
                selected = AssistantConsent.REFUSED,
                label = { stringResource(it.label) },
                onSelect = {},
                onCancel = {},
            )
        }
    }
}
