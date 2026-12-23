package al.bruno.weather.presentation.weather

import al.bruno.weather.presentation.ui.preview.WeatherPreviewTheme
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import al.bruno.weather.presentation.weather.component.WeatherComponent
import al.bruno.weather.presentation.weather.component.WeatherDetailsComponent
import al.bruno.weather.presentation.weather.component.WeatherTopBar
import al.bruno.weather.presentation.weather.component.WeatherTopBarHeight
import al.bruno.weather.presentation.weather.component.moments
import al.bruno.weather.presentation.weather.component.selectedStep
import al.bruno.weather.presentation.model.ForecastUiModel
import al.bruno.weather.presentation.model.WeatherUiModel
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import al.bruno.weather.presentation.weather.preview.WeatherUIStatePreviewProvider
import al.bruno.presentation.ui.R
import al.bruno.weather.presentation.weather.R as WeatherR
import al.bruno.weather.presentation.model.LoadState
import al.bruno.weather.presentation.weather.component.ContactItem
import al.bruno.weather.presentation.ui.ErrorContentComponent
import al.bruno.weather.presentation.weather.component.ForecastComponent
import al.bruno.weather.presentation.ui.HandleEffects
import al.bruno.weather.presentation.weather.component.LoadingContentComponent
import al.bruno.weather.presentation.weather.component.SearchEngine
import al.bruno.weather.presentation.ui.loadingBlur
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.progressSemantics
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

/** Connects [WeatherViewModel] to [WeatherUIScreen]. Everything visible lives in [WeatherUIScreen]. */
@Composable
fun WeatherRootScreen(
    onOpenSettings: () -> Unit,
    onChooseCity: () -> Unit,
    modifier: Modifier = Modifier,
    weatherViewModel: WeatherViewModel = koinViewModel(),
) {
    val weatherUIState by weatherViewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current
    val language = LocalConfiguration.current.locales[0].toLanguageTag()
    LaunchedEffect(language) { weatherViewModel.sendEvent(WeatherUIEvent.OnLanguageShown(language)) }
    LifecycleResumeEffect(weatherViewModel) {
        weatherViewModel.sendEvent(WeatherUIEvent.OnResumed)
        onPauseOrDispose {}
    }

    // One-shot effects: handled while STARTED, confirmed only after the snackbar is dismissed
    HandleEffects(weatherViewModel) { effect ->
        when (effect) {
            is WeatherUIEffect.ShowError ->
                snackbarHostState.showSnackbar(resources.getString(effect.message.text), duration = SnackbarDuration.Long)

            is WeatherUIEffect.ShowToast ->
                snackbarHostState.showSnackbar(resources.getString(effect.message.text), duration = SnackbarDuration.Short)

            WeatherUIEffect.ChooseCity -> onChooseCity()
        }
    }

    WeatherUIScreen(
        weatherUIState = weatherUIState,
        processWeatherUIEvent = weatherViewModel::sendEvent,
        onOpenSettings = onOpenSettings,
        onChooseCity = onChooseCity,
        modifier = modifier,
        snackbarHostState = snackbarHostState,
    )
}

/** Stateless weather screen: draws [weatherUIState] and reports user actions, so it can be previewed. */
@Composable
fun WeatherUIScreen(
    weatherUIState: WeatherUIState,
    processWeatherUIEvent: (WeatherUIEvent) -> Unit,
    onOpenSettings: () -> Unit,
    onChooseCity: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Box(modifier = modifier.fillMaxSize()) {
        WeatherContent(
            weatherUIState = weatherUIState,
            processWeatherUIEvent = processWeatherUIEvent,
            onOpenSettings = onOpenSettings,
            onChooseCity = onChooseCity,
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
    onOpenSettings: () -> Unit,
    onChooseCity: () -> Unit,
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
                errorMessages = stringResource(
                    if (state.isNotFound) WeatherR.string.city_not_found else R.string.general_error_message
                ),
                errorButton = stringResource(R.string.re_try)
            )
        }

        LoadState.NoLocation -> ErrorContentComponent(
            onRetry = onChooseCity,
            errorMessages = stringResource(WeatherR.string.no_location),
            errorButton = stringResource(WeatherR.string.choose_city),
        )

        LoadState.Loading, LoadState.Success -> {
            val isLoading = state is LoadState.Loading
            val loadingText = stringResource(R.string.loading)
            if (isLoading && weatherUIState.weatherUiModel == null) {
                LoadingContentComponent(text = loadingText, largeTemperature = weatherUIState.largeTemperature)
                return
            }
            var isSearching by remember { mutableStateOf(false) }
            // A new fetch closes the search
            LaunchedEffect(weatherUIState.requestId) { isSearching = false }

            val weather = weatherUIState.weatherUiModel
            val forecast = weatherUIState.forecastUiModel
            // Stays in place while the next city loads, so the old weather blurs instead of vanishing
            Box(modifier = modifier.fillMaxSize()) {
                if (weather == null || forecast == null) {
                    ErrorContentComponent(
                        onRetry = { processWeatherUIEvent(WeatherUIEvent.OnRetry) },
                        errorMessages = stringResource(R.string.general_error_message),
                        errorButton = stringResource(R.string.re_try)
                    )
                } else {
                    // A new city starts at the top, and at now
                    key(weather.id) {
                        WeatherDetails(
                            weather = weather,
                            forecast = forecast,
                            largeTemperature = weatherUIState.largeTemperature,
                            modifier = Modifier
                                // Screen readers should only see the search while it is open
                                .then(if (isSearching) Modifier.clearAndSetSemantics {} else Modifier)
                                .then(
                                    if (isLoading) Modifier.progressSemantics().semantics { contentDescription = loadingText }
                                    else Modifier
                                )
                                .loadingBlur(isLoading)
                        )
                    }
                }
                // Both are drawn after the weather, which they blur
                AnimatedVisibility(visible = !isSearching, enter = fadeIn(), exit = fadeOut()) {
                    WeatherTopBar(
                        city = weather?.name.takeUnless { isLoading } ?: weatherUIState.query,
                        largeTemperature = weatherUIState.largeTemperature,
                        onSearchClick = { isSearching = true },
                        onToggleTemperatureStyle = { processWeatherUIEvent(WeatherUIEvent.OnToggleTemperatureStyle) },
                        onOpenSettings = onOpenSettings,
                    )
                }
                AnimatedVisibility(visible = isSearching, enter = fadeIn(), exit = fadeOut()) {
                    SearchEngine(
                        itemsList = weatherUIState.cacheSearch,
                        onSearch = { processWeatherUIEvent(WeatherUIEvent.Search(it)) },
                        onDismiss = { isSearching = false },
                    ) { item ->
                        ContactItem(
                            contact = item,
                            onClick = {
                                isSearching = false
                                processWeatherUIEvent(WeatherUIEvent.OnSelectedItems(it.query))
                            },
                            onDelete = { processWeatherUIEvent(WeatherUIEvent.OnDeleteCacheSearch(it)) }
                        )
                    }
                }
            }
        }
    }
}

/** The weather, which scrolls under the top bar. Scrolling the forecast row changes the time the rest shows. */
@Composable
private fun WeatherDetails(
    weather: WeatherUiModel,
    forecast: ForecastUiModel,
    largeTemperature: Boolean,
    modifier: Modifier = Modifier
) {
    val locale = LocalConfiguration.current.locales[0]
    val moments = remember(weather, forecast, locale) { moments(weather, forecast, locale) }
    val forecastState = rememberLazyListState()
    val selected by remember(moments) {
        derivedStateOf { moments[forecastState.selectedStep.coerceIn(moments.indices)] }
    }
    val scope = rememberCoroutineScope()
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, top = WeatherTopBarHeight + 12.dp, end = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        item {
            WeatherComponent(
                moment = selected,
                largeTemperature = largeTemperature,
                onBackToNow = { scope.launch { forecastState.animateScrollToItem(0) } },
            )
        }
        item { ForecastComponent(moments = moments, listState = forecastState) }
        item { WeatherDetailsComponent(weatherUiModel = weather, moment = selected) }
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
            onOpenSettings = {},
            onChooseCity = {},
        )
    }
}
