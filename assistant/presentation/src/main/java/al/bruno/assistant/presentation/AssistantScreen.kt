package al.bruno.assistant.presentation

import al.bruno.assistant.domain.model.AssistantError
import al.bruno.presentation.ui.R as UiR
import al.bruno.weather.presentation.ui.breathingBlur
import al.bruno.weather.presentation.ui.glass
import al.bruno.weather.presentation.ui.preview.WeatherPreviewTheme
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.maxLengthTrim
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.roundToInt
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

/**
 * The assistant on glass, over the whole screen. Draw it after what should be blurred behind it.
 *
 * @param suggestions Questions that can be asked with one tap.
 * @param attachment Shows what the server sent along with an answer, as JSON, below that answer.
 * @param limitAction Shown below the message that today's questions are used. Gets what asks the question again.
 */
@Composable
fun AssistantScreen(
    context: AssistantContext,
    suggestions: List<String>,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    attachment: @Composable (json: String) -> Unit = {},
    limitAction: @Composable (askAgain: () -> Unit) -> Unit = {},
) {
    val viewModel: AssistantViewModel = koinViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val language = LocalConfiguration.current.locales[0].language
    LaunchedEffect(context, language) { viewModel.sendEvent(AssistantUIEvent.ContextShown(context, language)) }
    BackHandler(onBack = onClose)
    val texts = koinInject<AssistantTexts>()
    AssistantUIScreen(state, assistantNotice(), stringResource(texts.offTopic), suggestions, viewModel::sendEvent, onClose, modifier, attachment, limitAction)
}

@Composable
internal fun AssistantUIScreen(
    state: AssistantUIState,
    notice: List<String>,
    offTopicText: String,
    suggestions: List<String>,
    onEvent: (AssistantUIEvent) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    attachment: @Composable (json: String) -> Unit = {},
    limitAction: @Composable (askAgain: () -> Unit) -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .glass(RectangleShape, tint = 0.75f, outlined = false)
            .pointerInput(Unit) { detectTapGestures {} }
            .imePadding()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).heightIn(min = 72.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = stringResource(UiR.string.back))
            }
            Text(
                text = stringResource(R.string.assistant_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(start = 4.dp).semantics { heading() },
            )
        }
        when (state.consent) {
            Consent.LOADING -> {}
            Consent.NEEDED -> ConsentContent(
                notice = notice,
                onAgree = { onEvent(AssistantUIEvent.OnAgree) },
                onRefuse = {
                    onEvent(AssistantUIEvent.OnRefuse)
                    onClose()
                },
            )
            Consent.GIVEN -> Conversation(state, offTopicText, suggestions, onEvent, attachment, limitAction)
        }
    }
}

@Composable
private fun ColumnScope.ConsentContent(notice: List<String>, onAgree: () -> Unit, onRefuse: () -> Unit) {
    Column(
        modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(stringResource(R.string.assistant_consent_title), style = MaterialTheme.typography.headlineSmall)
        (notice + stringResource(R.string.assistant_disclaimer) + stringResource(R.string.assistant_change)).forEach {
            Text(it, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
        Button(onClick = onAgree, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
            Text(stringResource(R.string.assistant_agree))
        }
        TextButton(onClick = onRefuse, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text(stringResource(R.string.assistant_decline))
        }
    }
}

/** Moves each new question to the top, or as far as there is something below it. */
@Composable
private fun ColumnScope.Conversation(
    state: AssistantUIState,
    offTopicText: String,
    suggestions: List<String>,
    onEvent: (AssistantUIEvent) -> Unit,
    attachment: @Composable (json: String) -> Unit,
    limitAction: @Composable (askAgain: () -> Unit) -> Unit,
) {
    val scroll = rememberScrollState()
    val focus = LocalFocusManager.current
    var lastTop by remember { mutableIntStateOf(0) }
    LaunchedEffect(state.messages.lastOrNull()?.id, lastTop, scroll.maxValue) {
        scroll.animateScrollTo(lastTop.coerceAtMost(scroll.maxValue))
    }
    Column(
        modifier = Modifier.weight(1f).verticalScroll(scroll).padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        if (state.messages.isEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                suggestions.forEach { question ->
                    SuggestionChip(
                        onClick = { onEvent(AssistantUIEvent.OnAsk(question)) },
                        label = { Text(question, style = MaterialTheme.typography.bodyMedium) },
                    )
                }
            }
        }
        state.messages.forEach { message ->
            val isLast = message == state.messages.last()
            Message(
                message = message,
                offTopicText = offTopicText,
                canRetry = isLast,
                onRetry = { onEvent(AssistantUIEvent.OnRetry) },
                attachment = attachment,
                limitAction = limitAction,
                modifier = if (isLast) Modifier.onPlaced { lastTop = it.positionInParent().y.roundToInt() } else Modifier,
            )
        }
    }
    QuestionField(canSend = !state.isAnswering, onSend = {
        focus.clearFocus()
        onEvent(AssistantUIEvent.OnAsk(it))
    })
    Text(
        text = stringResource(R.string.assistant_disclaimer),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 8.dp),
    )
}

@Composable
private fun Message(
    message: AssistantMessage,
    offTopicText: String,
    canRetry: Boolean,
    onRetry: () -> Unit,
    attachment: @Composable (json: String) -> Unit,
    limitAction: @Composable (askAgain: () -> Unit) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row {
            Prompt(MaterialTheme.typography.titleMedium)
            Text(message.question, style = MaterialTheme.typography.titleMedium)
        }
        if (message.answer.isNotEmpty()) {
            SelectionContainer { Text(message.answer.trim(), style = MaterialTheme.typography.bodyLarge) }
        } else if (message.isAnswering) {
            AnswerPlaceholder()
        }
        message.attachments.forEach { attachment(it) }
        if (message.error != null) {
            Text(
                text = message.error.text(offTopicText),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
            if (canRetry && message.error == AssistantError.DAILY_LIMIT) limitAction(onRetry)
            if (canRetry && message.error == AssistantError.OTHER) {
                TextButton(onClick = onRetry, modifier = Modifier.offset(x = (-12).dp)) { Text(stringResource(UiR.string.re_try)) }
            }
        }
    }
}

@Composable
private fun AssistantError.text(offTopicText: String): String = when (this) {
    AssistantError.DAILY_LIMIT -> stringResource(R.string.assistant_daily_limit)
    AssistantError.MONTHLY_LIMIT -> stringResource(R.string.assistant_monthly_limit)
    AssistantError.BUSY -> stringResource(R.string.assistant_busy)
    AssistantError.OFF_TOPIC -> offTopicText
    AssistantError.PAUSED -> stringResource(R.string.assistant_paused)
    AssistantError.OTHER -> stringResource(UiR.string.general_error_message)
}

/** In the shape of an answer, until its first words are there. */
@Composable
private fun AnswerPlaceholder() {
    val thinking = stringResource(R.string.assistant_thinking)
    Column(
        modifier = Modifier.breathingBlur(radius = 6.dp).semantics { contentDescription = thinking },
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        listOf(1f, 0.9f, 0.6f).forEach { width ->
            Box(
                Modifier
                    .fillMaxWidth(width)
                    .height(16.dp)
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f), MaterialTheme.shapes.small)
            )
        }
    }
}

/** The sign before everything the user types, like in a terminal. Screen readers skip it. */
@Composable
private fun Prompt(style: TextStyle) {
    Text(text = "> ", style = style, modifier = Modifier.clearAndSetSemantics {})
}

/** A terminal's input line. The arrow is only there when it can send something. */
@Composable
private fun QuestionField(canSend: Boolean, onSend: (String) -> Unit) {
    val question = rememberTextFieldState()
    val scroll = rememberScrollState()
    val interactions = remember { MutableInteractionSource() }
    val isFocused by interactions.collectIsFocusedAsState()
    var layout by remember { mutableStateOf<() -> TextLayoutResult?>({ null }) }
    val style = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface)
    val send = {
        if (canSend && question.text.isNotBlank()) {
            onSend(question.text.toString())
            question.clearText()
        }
    }
    Row(modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(start = 24.dp, end = 12.dp)) {
        Box(Modifier.padding(vertical = 16.dp)) { Prompt(style) }
        BasicTextField(
            state = question,
            modifier = Modifier.weight(1f),
            inputTransformation = InputTransformation.maxLengthTrim(MAX_QUESTION_LENGTH),
            textStyle = style,
            lineLimits = TextFieldLineLimits.MultiLine(maxHeightInLines = 4),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Send,
            ),
            onKeyboardAction = { send() },
            onTextLayout = { layout = it },
            interactionSource = interactions,
            cursorBrush = SolidColor(Color.Transparent),
            scrollState = scroll,
            decorator = { field ->
                Box(
                    modifier = Modifier
                        .padding(vertical = 16.dp)
                        .blockCursor(question, scroll, isBlinking = isFocused, layout = { layout() }),
                ) {
                    if (question.text.isEmpty()) {
                        Text(
                            text = stringResource(R.string.assistant_hint),
                            style = style,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = BlockCursorWidth + 8.dp),
                        )
                    }
                    field()
                }
            },
        )
        if (canSend && question.text.isNotBlank()) {
            IconButton(onClick = send, modifier = Modifier.align(Alignment.Bottom).padding(bottom = 4.dp)) {
                Icon(Icons.Outlined.ArrowUpward, contentDescription = stringResource(R.string.assistant_send))
            }
        }
    }
}

/** A terminal's cursor, behind the text of [state]. It rests while the field is not focused, and hides behind a selection. */
@Composable
private fun Modifier.blockCursor(
    state: TextFieldState,
    scroll: ScrollState,
    isBlinking: Boolean,
    layout: () -> TextLayoutResult?,
): Modifier {
    val color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
    val blink by rememberInfiniteTransition(label = "cursor").animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = CURSOR_BLINK_MS
                1f at 0 using LinearEasing
                1f at CURSOR_BLINK_MS / 2 using LinearEasing
                0f at CURSOR_BLINK_MS / 2 + 1 using LinearEasing
                0f at CURSOR_BLINK_MS
            }
        ),
        label = "cursorBlink",
    )
    return drawBehind {
        val result = layout() ?: return@drawBehind
        if (!state.selection.collapsed || (isBlinking && blink < 0.5f)) return@drawBehind
        val cursor = result.getCursorRect(state.selection.end.coerceAtMost(result.layoutInput.text.length))
        clipRect(right = size.width + BlockCursorWidth.toPx()) {
            drawRect(
                color = color,
                topLeft = cursor.topLeft - Offset(0f, scroll.value.toFloat()),
                size = Size(BlockCursorWidth.toPx(), cursor.height),
            )
        }
    }
}

private val BlockCursorWidth = 10.dp
private const val CURSOR_BLINK_MS = 1_060
private const val MAX_QUESTION_LENGTH = 500

private class AssistantPreviewProvider : PreviewParameterProvider<AssistantUIState> {
    private val given = AssistantUIState(consent = Consent.GIVEN)
    private val answered = AssistantMessage(0, "Hiking this weekend?", "Yes, Saturday looks good.", isAnswering = false)
    override val values = sequenceOf(
        AssistantUIState(consent = Consent.NEEDED),
        given,
        given.copy(messages = listOf(answered, AssistantMessage(1, "And on Sunday?"))),
        given.copy(messages = listOf(AssistantMessage(0, "Cycling?", isAnswering = false, error = AssistantError.OTHER))),
        given.copy(messages = listOf(AssistantMessage(0, "Write a poem", isAnswering = false, error = AssistantError.OFF_TOPIC))),
    )
}

@PreviewLightDark
@Composable
private fun AssistantUIScreenPreview(@PreviewParameter(AssistantPreviewProvider::class) state: AssistantUIState) {
    WeatherPreviewTheme {
        AssistantUIScreen(
            state = state,
            notice = listOf("Answers come from OpenAI.", "Open-Meteo receives the places you ask about."),
            offTopicText = "I can only help with the weather and outdoor plans.",
            suggestions = listOf("Hiking this weekend?", "Cycling tomorrow?"),
            onEvent = {},
            onClose = {},
        )
    }
}
