package al.bruno.weather.presentation.weather.component

import al.bruno.weather.presentation.ui.SearchBarInput
import al.bruno.presentation.ui.R
import al.bruno.weather.presentation.weather.preview.PreviewData
import al.bruno.weather.presentation.ui.preview.WeatherPreviewTheme
import androidx.compose.ui.tooling.preview.PreviewLightDark
import al.bruno.weather.presentation.model.CacheSearchUiModel
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SearchEngine(
    query: String,
    itemsList: List<CacheSearchUiModel>,
    /** The search closes when this changes, e.g. when a new fetch starts. */
    closeKey: Any?,
    modifier: Modifier = Modifier,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    onItemSelected: (CacheSearchUiModel) -> Unit,
    onDismiss: () -> Unit,
    leadingIcon: @Composable (() -> Unit)? = null,
    /** Shown at the end of the bar while the search is closed. */
    closedTrailingIcon: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    contentDescription: String,
    shape: RoundedCornerShape = RoundedCornerShape(8.dp),
    itemContent: @Composable (CacheSearchUiModel, (CacheSearchUiModel) -> Unit) -> Unit,
) {
    // Manage search state internally
    var isSearching by remember { mutableStateOf(false) }
    LaunchedEffect(closeKey) { isSearching = false }

    // Close without searching (back arrow or system back)
    val dismissSearch: () -> Unit = {
        isSearching = false
        onDismiss()
    }
    SearchBarInput(
        query = query,
        onQueryChange = onQueryChange,
        onSearch = onSearch,
        expanded = isSearching,
        onExpandedChange = { expanded -> if (expanded) isSearching = true else dismissSearch() },
        modifier = modifier.fillMaxWidth(),
        leadingIcon = leadingIcon ?: {
            if (isSearching) {
                IconButton(onClick = dismissSearch) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = stringResource(R.string.back)
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = contentDescription
                )
            }
        },
        trailingIcon = {
            if (isSearching && query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Outlined.Clear,
                        contentDescription = stringResource(R.string.clear)
                    )
                }
            } else if (!isSearching) {
                closedTrailingIcon?.invoke()
            }
        },
        placeholder = placeholder,
        shape = shape,
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {
            items(
                count = itemsList.size,
                itemContent = { index ->
                    itemContent(itemsList[index]) {
                        onItemSelected(itemsList[index])
                        isSearching = false
                    }
                }
            )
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
            closeKey = null,
            onQueryChange = {},
            onSearch = {},
            onItemSelected = {},
            onDismiss = {},
            contentDescription = "Search",
            itemContent = { item, onClick -> ContactItem(contact = item, onClick = onClick, onDelete = {}) },
        )
    }
}
