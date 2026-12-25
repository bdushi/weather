package al.bruno.assistant.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import org.koin.compose.koinInject

/** What the user has to know before agreeing, one sentence or two each. */
@Composable
fun assistantNotice(): List<String> {
    val texts = koinInject<AssistantTexts>()
    return listOf(
        stringResource(R.string.assistant_consent_sent, stringResource(texts.sharedInfo)),
        stringResource(R.string.assistant_consent_training),
        stringResource(texts.lookupInfo),
    )
}
