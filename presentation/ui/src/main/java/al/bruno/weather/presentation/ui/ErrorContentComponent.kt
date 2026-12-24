package al.bruno.weather.presentation.ui

import al.bruno.weather.presentation.ui.preview.WeatherPreviewTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Shown instead of the weather: what is wrong, and the one thing to do about it.
 *
 * @param symbol Takes the place of the large temperature. Not read out by screen readers.
 */
@Composable
fun ErrorContentComponent(
    title: String,
    button: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String? = null,
    symbol: String = "–°",
) {
    Column(modifier = modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 8.dp)) {
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = symbol,
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 112.sp, lineHeight = 128.sp),
                modifier = Modifier.clearAndSetSemantics {},
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 16.dp).semantics { heading() },
            )
            if (text != null) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
        // Same place and size as the main button of the onboarding and the settings
        Button(onClick = onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) { Text(button) }
    }
}

@PreviewLightDark
@Composable
private fun ErrorContentComponentPreview() {
    WeatherPreviewTheme {
        ErrorContentComponent(
            title = "City not found",
            text = "Check the spelling, or try a bigger city nearby.",
            button = "Edit search",
            onClick = {},
            symbol = "?°",
        )
    }
}
