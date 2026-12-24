package al.bruno.weather.presentation.weather.component

import al.bruno.presentation.ui.R
import al.bruno.weather.presentation.model.CacheSearchUiModel
import al.bruno.weather.presentation.model.CitySuggestionUiModel
import al.bruno.weather.presentation.ui.breathingBlur
import al.bruno.weather.presentation.ui.glass
import al.bruno.weather.presentation.ui.preview.WeatherPreviewTheme
import al.bruno.weather.presentation.weather.R as WeatherR
import al.bruno.weather.presentation.weather.preview.PreviewData
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp

/**
 * Full-screen search on glass, with the saved searches and the suggestions below the field. Shown only while searching.
 *
 * @param isLoadingSuggestions Shimmers the old [suggestions], or placeholders if there are none.
 * @param onDismiss Closed without searching: back arrow or system back.
 * @param query Only the user changes it: weather that loads meanwhile must not.
 * @param notFoundCity The last search, if it found nothing.
 */
@Composable
internal fun SearchEngine(
    itemsList: List<CacheSearchUiModel>,
    suggestions: List<CitySuggestionUiModel>,
    isLoadingSuggestions: Boolean,
    onTextChange: (String) -> Unit,
    onSuggestionClick: (CitySuggestionUiModel) -> Unit,
    onSearch: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    query: TextFieldState = rememberTextFieldState(),
    notFoundCity: String? = null,
    itemContent: @Composable (CacheSearchUiModel) -> Unit,
) {
    BackHandler(onBack = onDismiss)
    val currentOnTextChange by rememberUpdatedState(onTextChange)
    LaunchedEffect(query) { snapshotFlow { query.text.toString() }.collect { currentOnTextChange(it) } }
    Column(
        modifier = modifier
            .fillMaxSize()
            .glass(RectangleShape, tint = 0.75f, outlined = false)
            // Keep touches away from the weather behind
            .pointerInput(Unit) { detectTapGestures {} }
    ) {
        SearchField(query, onSearch, onDismiss)
        // Until the name is changed
        if (notFoundCity != null && query.text.trim() == notFoundCity) CityNotFound()
        LazyColumn(modifier = Modifier.weight(1f).imePadding()) {
            items(itemsList) { itemContent(it) }
            items(suggestions) {
                val shimmer = if (isLoadingSuggestions) Modifier.breathingBlur(radius = 6.dp) else Modifier
                SuggestionItem(it, onSuggestionClick, shimmer)
            }
            if (isLoadingSuggestions && suggestions.isEmpty()) {
                items(PLACEHOLDER_COUNT) { SuggestionPlaceholder(Modifier.breathingBlur(radius = 6.dp)) }
            }
        }
    }
}

private const val PLACEHOLDER_COUNT = 3

@Composable
private fun CityNotFound() {
    Column(
        modifier = Modifier
            .padding(horizontal = 28.dp, vertical = 8.dp)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }
    ) {
        Text(text = stringResource(WeatherR.string.city_not_found), style = MaterialTheme.typography.titleMedium)
        Text(
            text = stringResource(WeatherR.string.city_not_found_text),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

/** Same place and shape as [WeatherTopBar], so the bar seems to turn into the search field. */
@Composable
private fun SearchField(
    query: TextFieldState,
    onSearch: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Row(
        modifier = Modifier
            .padding(horizontal = 12.dp, vertical = BarPadding)
            .fillMaxWidth()
            .height(BarHeight)
            .glass(CircleShape)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onDismiss) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = stringResource(R.string.back))
        }
        BasicTextField(
            state = query,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp)
                .focusRequester(focusRequester),
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
            lineLimits = TextFieldLineLimits.SingleLine,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            onKeyboardAction = { onSearch(query.text.toString()) },
            cursorBrush = SolidColor(MaterialTheme.colorScheme.onSurface),
            decorator = { field ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (query.text.isEmpty()) {
                        Text(
                            text = stringResource(R.string.search),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    field()
                }
            },
        )
        // Stays visible, but faded, while there is nothing to clear
        IconButton(onClick = { query.clearText() }, enabled = query.text.isNotEmpty()) {
            Icon(Icons.Outlined.Clear, contentDescription = stringResource(R.string.clear))
        }
    }
}

@PreviewLightDark
@Composable
private fun SearchEnginePreview() {
    WeatherPreviewTheme {
        SearchEngine(
            itemsList = PreviewData.searches,
            suggestions = emptyList(),
            isLoadingSuggestions = false,
            onTextChange = {},
            onSuggestionClick = {},
            onSearch = {},
            onDismiss = {},
            query = rememberTextFieldState("Osloo"),
            notFoundCity = "Osloo",
            itemContent = { ContactItem(contact = it, onClick = {}, onDelete = {}) },
        )
    }
}

@PreviewLightDark
@Composable
private fun SearchSuggestionsPreview() {
    WeatherPreviewTheme {
        SearchEngine(
            itemsList = PreviewData.searches.take(1),
            suggestions = PreviewData.suggestions,
            isLoadingSuggestions = false,
            onTextChange = {},
            onSuggestionClick = {},
            onSearch = {},
            onDismiss = {},
            query = rememberTextFieldState("Tir"),
            itemContent = { ContactItem(contact = it, onClick = {}, onDelete = {}) },
        )
    }
}
