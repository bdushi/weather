package al.bruno.weather.presentation.weather.component

import al.bruno.presentation.ui.R
import al.bruno.weather.presentation.ui.preview.WeatherPreviewTheme
import al.bruno.weather.presentation.weather.preview.PreviewData
import androidx.compose.ui.tooling.preview.PreviewLightDark
import al.bruno.weather.presentation.model.CacheSearchUiModel
import al.bruno.weather.presentation.model.CitySuggestionUiModel
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Place

/** An earlier search, which can be deleted. */
@Composable
internal fun ContactItem(
    contact: CacheSearchUiModel,
    onClick: (CacheSearchUiModel) -> Unit,
    onDelete: (CacheSearchUiModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    CityRow(Icons.Outlined.History, contact.query, contact.region, onClick = { onClick(contact) }, modifier) {
        IconButton(onClick = {
            onDelete(contact)
        }) {
            Icon(
                imageVector = Icons.Outlined.Clear,
                contentDescription = stringResource(R.string.delete)
            )
        }
    }
}

/** A city that matches what is being typed. */
@Composable
internal fun SuggestionItem(
    suggestion: CitySuggestionUiModel,
    onClick: (CitySuggestionUiModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    CityRow(Icons.Outlined.Place, suggestion.name, suggestion.region, onClick = { onClick(suggestion) }, modifier)
}

/** In the shape of a [SuggestionItem], until the first suggestions are there. Not read out by screen readers. */
@Composable
internal fun SuggestionPlaceholder(modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
    val shape = MaterialTheme.shapes.small
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(20.dp).background(color, CircleShape))
        Column(modifier = Modifier.padding(horizontal = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.size(width = 96.dp, height = 16.dp).background(color, shape))
            Box(Modifier.size(width = 168.dp, height = 12.dp).background(color, shape))
        }
    }
}

/**
 * A city in the search. As high without a [trailing] button as with one.
 *
 * @param region Left out when empty.
 */
@Composable
private fun CityRow(
    icon: ImageVector,
    name: String,
    region: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    TextButton(
        onClick = onClick,
        shape = RoundedCornerShape(2.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
            Column(modifier = Modifier.weight(1f).padding(horizontal = 8.dp)) {
                Text(text = name, style = MaterialTheme.typography.bodyLarge)
                if (region.isNotEmpty()) {
                    Text(
                        text = region,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            trailing()
        }
    }
}

@PreviewLightDark
@Composable
private fun ContactItemPreview() {
    WeatherPreviewTheme {
        Column {
            ContactItem(contact = PreviewData.searches.first(), onClick = {}, onDelete = {})
            SuggestionItem(suggestion = PreviewData.suggestions.first(), onClick = {})
            SuggestionPlaceholder()
        }
    }
}
