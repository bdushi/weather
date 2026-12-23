package al.bruno.weather.presentation.weather.component

import al.bruno.presentation.ui.R
import al.bruno.weather.presentation.model.CacheSearchUiModel
import al.bruno.weather.presentation.ui.glass
import al.bruno.weather.presentation.ui.preview.WeatherPreviewTheme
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp

/** Full-screen search on glass, with the saved searches below the field. Shown only while searching. */
@Composable
internal fun SearchEngine(
    query: String,
    itemsList: List<CacheSearchUiModel>,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    /** Closed without searching: back arrow or system back. */
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    itemContent: @Composable (CacheSearchUiModel) -> Unit,
) {
    BackHandler(onBack = onDismiss)
    Column(
        modifier = modifier
            .fillMaxSize()
            .glass(RectangleShape, tint = 0.75f, outlined = false)
            // Keep touches away from the weather behind
            .pointerInput(Unit) { detectTapGestures {} }
    ) {
        SearchField(query, onQueryChange, onSearch, onDismiss)
        LazyColumn(modifier = Modifier.weight(1f).imePadding()) {
            items(itemsList) { itemContent(it) }
        }
    }
}

/** Same place and shape as [WeatherTopBar], so the bar seems to turn into the search field. */
@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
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
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp)
                .focusRequester(focusRequester),
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearch(query) }),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.onSurface),
            decorationBox = { field ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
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
        IconButton(onClick = { onQueryChange("") }, enabled = query.isNotEmpty()) {
            Icon(Icons.Outlined.Clear, contentDescription = stringResource(R.string.clear))
        }
    }
}

@PreviewLightDark
@Composable
private fun SearchEnginePreview() {
    WeatherPreviewTheme {
        SearchEngine(
            query = "Tirana",
            itemsList = PreviewData.searches,
            onQueryChange = {},
            onSearch = {},
            onDismiss = {},
            itemContent = { ContactItem(contact = it, onClick = {}, onDelete = {}) },
        )
    }
}
