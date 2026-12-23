package al.bruno.weather.presentation.settings.city

import al.bruno.weather.presentation.settings.R
import al.bruno.weather.presentation.ui.rememberSyncedTextFieldState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp

/** Text field and one-tap choices for the default city. Used by the onboarding and the settings. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CitySelection(
    state: CityUIState,
    onEvent: (CityUIEvent) -> Unit,
    /** "My location" was picked without the permission for it. */
    onAskLocation: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val label = stringResource(R.string.default_city)
    val style = MaterialTheme.typography.displaySmall
    val quiet = MaterialTheme.colorScheme.onSurfaceVariant
    val ink = MaterialTheme.colorScheme.onSurface

    val field = rememberSyncedTextFieldState(state.fieldText) { onEvent(CityUIEvent.OnTextChange(it)) }

    Column(modifier = modifier.fillMaxWidth()) {
        BasicTextField(
            state = field,
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = label },
            textStyle = style.copy(color = ink),
            lineLimits = TextFieldLineLimits.SingleLine,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Done,
            ),
            onKeyboardAction = { onEvent(CityUIEvent.OnSave) },
            cursorBrush = SolidColor(ink),
            decorator = { innerField ->
                Box {
                    if (field.text.isEmpty()) {
                        Text(
                            text = stringResource(
                                if (state.useLocation && state.detecting) R.string.my_location else R.string.your_city
                            ),
                            style = style,
                            color = quiet,
                            maxLines = 1,
                        )
                    }
                    innerField()
                }
            },
        )
        HorizontalDivider(modifier = Modifier.padding(top = 12.dp), color = ink)
        val locationNotFound = state.useLocation && state.hasLocationPermission && !state.detecting && state.detectedCity == null
        val isProblem = state.check == CityCheck.NOT_FOUND || state.locationDenied || locationNotFound
        Text(
            text = stringResource(
                when {
                    state.check == CityCheck.NOT_FOUND -> R.string.default_city_not_found
                    state.locationDenied -> R.string.location_denied
                    locationNotFound -> R.string.location_not_found
                    state.detecting && state.useLocation && state.detectedCity == null -> R.string.finding_city
                    else -> R.string.city_hint
                }
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = if (isProblem) ink else quiet,
            modifier = Modifier
                .padding(top = 8.dp, bottom = 16.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = state.hasLocationPermission && state.useLocation,
                onClick = {
                    focusManager.clearFocus()
                    if (state.hasLocationPermission) onEvent(CityUIEvent.OnUseLocation) else onAskLocation()
                },
                label = { Text(stringResource(R.string.my_location)) },
            )
            SuggestedCities.forEach { city ->
                FilterChip(
                    selected = !state.useLocation && city.equals(state.text.trim(), ignoreCase = true),
                    onClick = {
                        focusManager.clearFocus()
                        onEvent(CityUIEvent.OnCityPicked(city))
                    },
                    label = { Text(city) },
                )
            }
        }
    }
}
