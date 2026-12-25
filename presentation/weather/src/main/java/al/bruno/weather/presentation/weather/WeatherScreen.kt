package al.bruno.weather.presentation.weather

import al.bruno.assistant.presentation.AssistantButton
import al.bruno.assistant.presentation.AssistantConsentViewModel
import al.bruno.assistant.presentation.AssistantContext
import al.bruno.assistant.presentation.AssistantScreen
import al.bruno.domain.weather.model.WeatherModel
import al.bruno.presentation.ui.R
import al.bruno.subscription.presentation.SubscriptionLimitAction
import al.bruno.weather.presentation.model.ForecastUiModel
import al.bruno.weather.presentation.model.LoadState
import al.bruno.weather.presentation.model.WeatherUiModel
import al.bruno.weather.presentation.ui.ErrorContentComponent
import al.bruno.weather.presentation.ui.HandleEffects
import al.bruno.weather.presentation.ui.loadingBlur
import al.bruno.weather.presentation.ui.preview.WeatherPreviewTheme
import al.bruno.weather.presentation.weather.R as WeatherR
import al.bruno.weather.presentation.weather.component.ContactItem
import al.bruno.weather.presentation.weather.component.ForecastComponent
import al.bruno.weather.presentation.weather.component.LoadingContentComponent
import al.bruno.weather.presentation.weather.component.PlaceForecastComponent
import al.bruno.weather.presentation.weather.component.PlaceForecastReader
import al.bruno.weather.presentation.weather.component.SearchEngine
import al.bruno.weather.presentation.weather.component.WeatherComponent
import al.bruno.weather.presentation.weather.component.WeatherDetailsComponent
import al.bruno.weather.presentation.weather.component.WeatherTopBar
import al.bruno.weather.presentation.weather.component.WeatherTopBarHeight
import al.bruno.weather.presentation.weather.component.forecastText
import al.bruno.weather.presentation.weather.component.moments
import al.bruno.weather.presentation.weather.component.selectedStep
import al.bruno.weather.presentation.weather.preview.WeatherUIStatePreviewProvider
import al.bruno.weather.presentation.weathermodel.WeatherModelSheet
import al.bruno.weather.presentation.weathermodel.WeatherModelViewModel
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

/** Connects [WeatherViewModel] to [WeatherUIScreen]. [WeatherModelViewModel] saves another model, which loads the weather again. */
@Composable
fun WeatherRootScreen(
    onOpenSettings: () -> Unit,
    onChooseCity: () -> Unit,
    modifier: Modifier = Modifier,
    weatherViewModel: WeatherViewModel = koinViewModel(),
    assistantConsentViewModel: AssistantConsentViewModel = koinViewModel(),
    weatherModelViewModel: WeatherModelViewModel = koinViewModel(),
) {
    val weatherUIState by weatherViewModel.state.collectAsStateWithLifecycle()
    val assistantConsent by assistantConsentViewModel.consent.collectAsStateWithLifecycle()
    var showModels by rememberSaveable { mutableStateOf(false) }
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
        onOpenModel = { showModels = true },
        showsAssistant = assistantConsent.showsAssistant,
        snackbarHostState = snackbarHostState,
    )
    weatherUIState.weatherModel?.takeIf { showModels }?.let { model ->
        WeatherModelSheet(
            selected = model,
            onSelect = weatherModelViewModel::select,
            onDismiss = { showModels = false },
        )
    }
}

/** Stateless weather screen: draws [weatherUIState] and reports user actions, so it can be previewed. */
@Composable
fun WeatherUIScreen(
    weatherUIState: WeatherUIState,
    processWeatherUIEvent: (WeatherUIEvent) -> Unit,
    onOpenSettings: () -> Unit,
    onChooseCity: () -> Unit,
    onOpenModel: () -> Unit,
    modifier: Modifier = Modifier,
    showsAssistant: Boolean = false,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Box(modifier = modifier.fillMaxSize()) {
        WeatherContent(
            weatherUIState = weatherUIState,
            processWeatherUIEvent = processWeatherUIEvent,
            onOpenSettings = onOpenSettings,
            onChooseCity = onChooseCity,
            onOpenModel = onOpenModel,
            showsAssistant = showsAssistant,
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
    onOpenModel: () -> Unit,
    showsAssistant: Boolean,
    modifier: Modifier = Modifier
) {
    val loadState = weatherUIState.loadState
    if (loadState == LoadState.NoLocation) {
        ErrorContentComponent(
            title = stringResource(WeatherR.string.no_location),
            button = stringResource(WeatherR.string.choose_city),
            onClick = onChooseCity,
            modifier = modifier,
        )
        return
    }
    val weather = weatherUIState.weatherUiModel
    val forecast = weatherUIState.forecastUiModel
    val isLoading = loadState == LoadState.Loading
    val loadingText = stringResource(R.string.loading)
    if (isLoading && weather == null) {
        LoadingContentComponent(text = loadingText, largeTemperature = weatherUIState.largeTemperature)
        return
    }
    val isNotFound = loadState is LoadState.Error && loadState.isNotFound
    // After a city that was not found, the last weather stays behind the search
    val showsWeather = weather != null && forecast != null && (loadState !is LoadState.Error || isNotFound)
    var isSearching by remember { mutableStateOf(false) }
    // A new fetch closes the search
    LaunchedEffect(weatherUIState.requestId) { isSearching = false }
    val showsSearch = isSearching || (isNotFound && showsWeather)

    var isAssistantOpen by rememberSaveable { mutableStateOf(false) }
    val canAsk = showsAssistant && showsWeather && !isLoading && !showsSearch

    // Screen readers should only see the search or the assistant while it is open
    val behindSearch = if (showsSearch || (canAsk && isAssistantOpen)) Modifier.clearAndSetSemantics {} else Modifier
    // Stays in place while the next city loads, so the old weather blurs instead of vanishing
    Box(modifier = modifier.fillMaxSize()) {
        when {
            showsWeather -> {
                // A new city starts at the top, and at now
                key(weather.id) {
                    WeatherDetails(
                        weather = weather,
                        forecast = forecast,
                        largeTemperature = weatherUIState.largeTemperature,
                        weatherModel = weatherUIState.weatherModel,
                        onOpenModel = onOpenModel,
                        bottomSpace = if (showsAssistant) AssistantButtonSpace else 24.dp,
                        modifier = behindSearch
                            .then(
                                if (isLoading) Modifier.progressSemantics().semantics { contentDescription = loadingText }
                                else Modifier
                            )
                            .loadingBlur(isLoading)
                    )
                }
            }

            // The same name would not be found again, so change it instead of retrying
            isNotFound -> ErrorContentComponent(
                title = stringResource(WeatherR.string.city_not_found),
                text = stringResource(WeatherR.string.city_not_found_text),
                button = stringResource(WeatherR.string.edit_search),
                onClick = { isSearching = true },
                symbol = "?°",
                modifier = behindSearch,
            )

            else -> ErrorContentComponent(
                title = stringResource(R.string.general_error_message),
                button = stringResource(R.string.re_try),
                onClick = { processWeatherUIEvent(WeatherUIEvent.OnRetry) },
                modifier = behindSearch,
            )
        }
        // Both are drawn after the weather, which they blur
        AnimatedVisibility(visible = !showsSearch && !(canAsk && isAssistantOpen), enter = fadeIn(), exit = fadeOut()) {
            WeatherTopBar(
                city = weather?.name.takeIf { showsWeather && !isLoading } ?: weatherUIState.query,
                largeTemperature = weatherUIState.largeTemperature,
                onSearchClick = { isSearching = true },
                onToggleTemperatureStyle =
                    if (showsWeather) ({ processWeatherUIEvent(WeatherUIEvent.OnToggleTemperatureStyle) }) else null,
                onOpenSettings = onOpenSettings,
            )
        }
        AnimatedVisibility(visible = showsSearch, enter = fadeIn(), exit = fadeOut()) {
            SearchEngine(
                itemsList = weatherUIState.shownSearches,
                suggestions = weatherUIState.shownSuggestions,
                isLoadingSuggestions = weatherUIState.isLoadingSuggestions,
                onTextChange = { processWeatherUIEvent(WeatherUIEvent.OnSearchTextChanged(it)) },
                onSuggestionClick = { processWeatherUIEvent(WeatherUIEvent.OnSuggestionSelected(it)) },
                onSearch = { processWeatherUIEvent(WeatherUIEvent.Search(it)) },
                onDismiss = {
                    isSearching = false
                    processWeatherUIEvent(WeatherUIEvent.OnSearchDismissed)
                },
                notFoundCity = weatherUIState.query.takeIf { isNotFound },
                // A name that was not found is there to be corrected
                query = rememberTextFieldState(if (isNotFound) weatherUIState.query else ""),
            ) { item ->
                ContactItem(
                    contact = item,
                    onClick = {
                        isSearching = false
                        processWeatherUIEvent(WeatherUIEvent.OnSelectedItems(it))
                    },
                    onDelete = { processWeatherUIEvent(WeatherUIEvent.OnDeleteCacheSearch(it)) }
                )
            }
        }
        AnimatedVisibility(
            visible = canAsk && !isAssistantOpen,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = AssistantButtonMargin),
        ) {
            AssistantButton(onClick = { isAssistantOpen = true })
        }
        AnimatedVisibility(visible = canAsk && isAssistantOpen, enter = fadeIn(), exit = fadeOut()) {
            if (weather != null && forecast != null) {
                val placeForecasts = koinInject<PlaceForecastReader>()
                AssistantScreen(
                    context = remember(weather, forecast, weatherUIState.weatherModel) {
                        AssistantContext(
                            topic = weather.id.toString(),
                            text = forecastText(weather, forecast),
                            source = weatherUIState.weatherModel?.code,
                        )
                    },
                    suggestions = listOf(
                        stringResource(WeatherR.string.assistant_hiking),
                        stringResource(WeatherR.string.assistant_cycling),
                        stringResource(WeatherR.string.assistant_running),
                    ),
                    onClose = { isAssistantOpen = false },
                    attachment = { json ->
                        remember(json) { placeForecasts.read(json) }?.let { PlaceForecastComponent(it) }
                    },
                    limitAction = { askAgain -> SubscriptionLimitAction(onSubscribed = askAgain) },
                )
            }
        }
    }
}

private val AssistantButtonMargin = 16.dp

/** Lets the last row scroll up from under the assistant's button. */
private val AssistantButtonSpace = 96.dp

/** The weather, which scrolls under the top bar. Scrolling the forecast row changes the time the rest shows. */
@Composable
private fun WeatherDetails(
    weather: WeatherUiModel,
    forecast: ForecastUiModel,
    largeTemperature: Boolean,
    weatherModel: WeatherModel?,
    onOpenModel: () -> Unit,
    bottomSpace: Dp,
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
        contentPadding = PaddingValues(start = 12.dp, top = WeatherTopBarHeight + 12.dp, end = 12.dp, bottom = bottomSpace),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        item {
            WeatherComponent(
                moment = selected,
                largeTemperature = largeTemperature,
                onBackToNow = { scope.launch { forecastState.animateScrollToItem(0) } },
            )
        }
        item { ForecastComponent(moments, forecastState, weatherModel, onOpenModel) }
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
            onOpenModel = {},
        )
    }
}
