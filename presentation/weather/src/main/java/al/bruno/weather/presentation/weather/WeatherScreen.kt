package al.bruno.weather.presentation.weather

import al.bruno.weather.presentation.ui.preview.WeatherPreviewTheme
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import al.bruno.weather.presentation.weather.component.TemperatureStyleButton
import al.bruno.weather.presentation.weather.component.WeatherComponent
import al.bruno.weather.presentation.weather.component.WeatherDetailsComponent
import al.bruno.weather.presentation.weather.preview.WeatherUIStatePreviewProvider
import al.bruno.presentation.ui.R
import al.bruno.weather.presentation.model.LoadState
import al.bruno.weather.presentation.weather.component.ContactItem
import al.bruno.weather.presentation.ui.ErrorContentComponent
import al.bruno.weather.presentation.weather.component.ForecastComponent
import al.bruno.weather.presentation.ui.HandleEffects
import al.bruno.weather.presentation.weather.component.LoadingContentComponent
import al.bruno.weather.presentation.weather.component.SearchEngine
import al.bruno.weather.presentation.ui.loadingBlur
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

/** Connects [WeatherViewModel] to [WeatherUIScreen]. Everything visible lives in [WeatherUIScreen]. */
@Composable
fun WeatherRootScreen(
    modifier: Modifier = Modifier,
    weatherViewModel: WeatherViewModel = koinViewModel(),
) {
    val weatherUIState by weatherViewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // One-shot effects: handled while STARTED, confirmed only after the snackbar is dismissed
    HandleEffects(weatherViewModel) { effect ->
        when (effect) {
            is WeatherUIEffect.ShowError ->
                snackbarHostState.showSnackbar(message = effect.message, duration = SnackbarDuration.Long)

            is WeatherUIEffect.ShowToast ->
                snackbarHostState.showSnackbar(message = effect.message, duration = SnackbarDuration.Short)
        }
    }

    WeatherUIScreen(
        weatherUIState = weatherUIState,
        processWeatherUIEvent = weatherViewModel::sendEvent,
        modifier = modifier,
        snackbarHostState = snackbarHostState,
    )
}

/** Stateless weather screen: draws [weatherUIState] and reports user actions, so it can be previewed. */
@Composable
fun WeatherUIScreen(
    weatherUIState: WeatherUIState,
    processWeatherUIEvent: (WeatherUIEvent) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Box(modifier = modifier.fillMaxSize()) {
        WeatherContent(
            weatherUIState = weatherUIState,
            processWeatherUIEvent = processWeatherUIEvent,
        )
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun WeatherContent(
    weatherUIState: WeatherUIState,
    processWeatherUIEvent: (WeatherUIEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    when (val state = weatherUIState.loadState) {
        is LoadState.Error -> {
            ErrorContentComponent(
                onRetry = {
                    processWeatherUIEvent(
                        WeatherUIEvent.OnRetry
                    )
                },
                errorMessages = state.message ?: stringResource(R.string.general_error_message),
                errorButton = stringResource(R.string.re_try)
            )
        }

        LoadState.Loading, LoadState.Success -> {
            val isLoading = state is LoadState.Loading
            val loadingText = stringResource(R.string.loading)
            if (isLoading && weatherUIState.weatherUiModel == null) {
                LoadingContentComponent(text = loadingText, largeTemperature = weatherUIState.largeTemperature)
                return
            }
            // Stays in place while the next city loads, so the old weather blurs instead of vanishing
            Column(
                modifier = modifier
                    .fillMaxSize()
            ) {
                SearchEngine(
                    query = weatherUIState.query,
                    itemsList = weatherUIState.cacheSearch,
                    closeKey = weatherUIState.requestId,
                    modifier = Modifier.fillMaxWidth(),
                    onQueryChange = { query ->
                        processWeatherUIEvent(
                            WeatherUIEvent.OnQueryChange(query)
                        )
                    },
                    onSearch = { query ->
                        processWeatherUIEvent(
                            WeatherUIEvent.Search(query)
                        )
                    },
                    onItemSelected = { query ->
                        processWeatherUIEvent(
                            WeatherUIEvent.OnSelectedItems(query.query)
                        )
                    },
                    onDismiss = { processWeatherUIEvent(WeatherUIEvent.OnSearchDismissed) },
                    closedTrailingIcon = {
                        TemperatureStyleButton(
                            largeTemperature = weatherUIState.largeTemperature,
                            onClick = { processWeatherUIEvent(WeatherUIEvent.OnToggleTemperatureStyle) },
                        )
                    },
                    placeholder = { Text(text = stringResource(id = R.string.search)) },
                    contentDescription = stringResource(id = R.string.search),
                    shape = RoundedCornerShape(8.dp),
                    itemContent = { t, onClick ->
                        ContactItem(
                            contact = t, onClick = onClick, onDelete = {
                                processWeatherUIEvent(
                                    WeatherUIEvent.OnDeleteCacheSearch(it)
                                )
                            })
                    }
                )
                // A new city starts at the top
                val listState = rememberLazyListState()
                LaunchedEffect(weatherUIState.weatherUiModel?.id) { listState.scrollToItem(0) }
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                        .then(
                            if (isLoading) Modifier.progressSemantics().semantics { contentDescription = loadingText }
                            else Modifier
                        )
                        .loadingBlur(isLoading)
                        .padding(12.dp)
                        .padding(top = 8.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    item {
                        weatherUIState.weatherUiModel?.let { weatherUiModel ->
                            WeatherComponent(
                                weatherUiModel = weatherUiModel,
                                largeTemperature = weatherUIState.largeTemperature,
                            )
                        } ?: run {
                            ErrorContentComponent(
                                onRetry = {
                                    processWeatherUIEvent(
                                        WeatherUIEvent.OnRetry
                                    )
                                },
                                errorMessages = stringResource(R.string.general_error_message),
                                errorButton = stringResource(R.string.re_try)
                            )
                        }
                    }
                    item {
                        weatherUIState.forecastUiModel?.let { forecastUiModel ->
                            // A new city starts at the beginning of its forecast
                            key(forecastUiModel.city.id) {
                                ForecastComponent(forecastUiModel = forecastUiModel)
                            }
                        } ?: run {
                            ErrorContentComponent(
                                onRetry = {
                                    processWeatherUIEvent(
                                        WeatherUIEvent.OnRetry
                                    )
                                },
                                errorMessages = stringResource(R.string.general_error_message),
                                errorButton = stringResource(R.string.re_try)
                            )
                        }
                    }
                    weatherUIState.weatherUiModel?.let { weatherUiModel ->
                        item { WeatherDetailsComponent(weatherUiModel = weatherUiModel) }
                    }
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun WeatherUIScreenPreview(
    @PreviewParameter(WeatherUIStatePreviewProvider::class) weatherUIState: WeatherUIState,
) {
    WeatherPreviewTheme {
        WeatherUIScreen(
            weatherUIState = weatherUIState,
            processWeatherUIEvent = {},
        )
    }
}
