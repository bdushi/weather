package al.bruno.weather.presentation.settings

import al.bruno.assistant.domain.model.AssistantConsent
import al.bruno.assistant.presentation.AssistantConsentViewModel
import al.bruno.domain.weather.language.AppLanguage
import al.bruno.domain.weather.model.WeatherModel
import al.bruno.domain.weather.theme.AppTheme
import al.bruno.presentation.ui.R as UiR
import al.bruno.subscription.presentation.SubscriptionPlace
import al.bruno.subscription.presentation.SubscriptionPlan
import al.bruno.subscription.presentation.subscriptionPlan
import al.bruno.weather.core.common.android.openSafely
import al.bruno.weather.presentation.settings.about.AboutPage
import al.bruno.weather.presentation.settings.about.AppVersion
import al.bruno.weather.presentation.settings.about.rememberAppVersion
import al.bruno.weather.presentation.settings.assistant.AssistantSheet
import al.bruno.weather.presentation.settings.assistant.label
import al.bruno.weather.presentation.settings.city.CityCheck
import al.bruno.weather.presentation.settings.city.CitySelection
import al.bruno.weather.presentation.settings.city.CityUIEffect
import al.bruno.weather.presentation.settings.city.CityUIEvent
import al.bruno.weather.presentation.settings.city.CityUIState
import al.bruno.weather.presentation.settings.city.CityViewModel
import al.bruno.weather.presentation.settings.language.LanguageSheet
import al.bruno.weather.presentation.settings.language.LanguageViewModel
import al.bruno.weather.presentation.settings.language.label
import al.bruno.weather.presentation.settings.theme.ThemeSheet
import al.bruno.weather.presentation.settings.theme.ThemeViewModel
import al.bruno.weather.presentation.settings.theme.label
import al.bruno.weather.presentation.ui.HandleEffects
import al.bruno.weather.presentation.ui.preview.WeatherPreviewTheme
import al.bruno.weather.presentation.weathermodel.R as ModelR
import al.bruno.weather.presentation.weathermodel.WeatherModelSheet
import al.bruno.weather.presentation.weathermodel.WeatherModelViewModel
import al.bruno.weather.presentation.weathermodel.label
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

internal enum class SettingsPage { LIST, CITY, ABOUT }

/**
 * Connects [CityViewModel], [LanguageViewModel], [ThemeViewModel], [WeatherModelViewModel] and
 * [AssistantConsentViewModel] to [SettingsUIScreen].
 *
 * @param onlyCity Shows only the city selection, and closes after it.
 */
@Composable
fun SettingsRootScreen(
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    onlyCity: Boolean = false,
    cityViewModel: CityViewModel = koinViewModel(),
    languageViewModel: LanguageViewModel = koinViewModel(),
    themeViewModel: ThemeViewModel = koinViewModel(),
    weatherModelViewModel: WeatherModelViewModel = koinViewModel(),
    assistantViewModel: AssistantConsentViewModel = koinViewModel(),
) {
    val cityState by cityViewModel.state.collectAsStateWithLifecycle()
    val language by languageViewModel.selected.collectAsStateWithLifecycle()
    val theme by themeViewModel.selected.collectAsStateWithLifecycle()
    val weatherModel by weatherModelViewModel.selected.collectAsStateWithLifecycle()
    val assistant by assistantViewModel.consent.collectAsStateWithLifecycle()
    val subscription = subscriptionPlan()
    val uriHandler = LocalUriHandler.current
    val packageName = LocalContext.current.packageName
    var page by rememberSaveable { mutableStateOf(if (onlyCity) SettingsPage.CITY else SettingsPage.LIST) }
    var showLanguages by rememberSaveable { mutableStateOf(false) }
    var showThemes by rememberSaveable { mutableStateOf(false) }
    var showModels by rememberSaveable { mutableStateOf(false) }
    var showAssistant by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(LocalConfiguration.current) { languageViewModel.refresh() }
    val permission = rememberLocationPermission { granted ->
        cityViewModel.sendEvent(if (granted) CityUIEvent.OnUseLocation else CityUIEvent.LocationDenied)
    }
    LaunchedEffect(permission.granted) {
        cityViewModel.sendEvent(CityUIEvent.PermissionChanged(permission.granted))
    }
    HandleEffects(cityViewModel) { effect ->
        when (effect) {
            CityUIEffect.Saved -> if (onlyCity) onClose() else page = SettingsPage.LIST
        }
    }
    val goBack = {
        if (page == SettingsPage.CITY) cityViewModel.sendEvent(CityUIEvent.OnDismiss)
        if (page == SettingsPage.LIST || onlyCity) onClose() else page = SettingsPage.LIST
    }
    BackHandler(onBack = goBack)

    SettingsUIScreen(
        page = page,
        cityState = cityState,
        language = language,
        theme = theme,
        weatherModel = weatherModel,
        assistant = assistant,
        subscription = subscription,
        version = rememberAppVersion(),
        onCityEvent = cityViewModel::sendEvent,
        onAskLocation = permission.request,
        onOpenCity = { page = SettingsPage.CITY },
        onOpenLanguage = { showLanguages = true },
        onOpenTheme = { showThemes = true },
        onOpenModel = { showModels = true },
        onOpenAssistant = { showAssistant = true },
        onOpenSubscription = {
            if (subscription.isActive) uriHandler.openSafely("https://play.google.com/store/account/subscriptions?package=$packageName")
            else subscription.open(SubscriptionPlace.SETTINGS)
        },
        onOpenAbout = { page = SettingsPage.ABOUT },
        onBack = goBack,
        modifier = modifier,
    )
    if (showLanguages) {
        LanguageSheet(
            selected = language,
            onSelect = languageViewModel::select,
            onDismiss = { showLanguages = false },
        )
    }
    if (showThemes) {
        ThemeSheet(
            selected = theme,
            onSelect = themeViewModel::select,
            onDismiss = { showThemes = false },
        )
    }
    weatherModel?.takeIf { showModels }?.let { model ->
        WeatherModelSheet(
            selected = model,
            onSelect = weatherModelViewModel::select,
            onDismiss = { showModels = false },
        )
    }
    if (showAssistant) {
        AssistantSheet(
            selected = assistant,
            onSelect = assistantViewModel::answer,
            onDismiss = { showAssistant = false },
        )
    }
}

/**
 * Stateless settings, so they can be previewed: the list, or a page opened from it.
 *
 * @param language Null follows the phone's language.
 * @param theme Null follows the phone's theme.
 * @param weatherModel Has no row while it is unknown.
 * @param assistant Has no row while it is unknown, or when this build has no assistant.
 * @param subscription Has a row when the user has it, or can buy it for an assistant that isn't turned off.
 */
@Composable
internal fun SettingsUIScreen(
    page: SettingsPage,
    cityState: CityUIState,
    language: AppLanguage?,
    theme: AppTheme?,
    weatherModel: WeatherModel?,
    assistant: AssistantConsent,
    subscription: SubscriptionPlan,
    version: AppVersion,
    onCityEvent: (CityUIEvent) -> Unit,
    onAskLocation: () -> Unit,
    onOpenCity: () -> Unit,
    onOpenLanguage: () -> Unit,
    onOpenTheme: () -> Unit,
    onOpenModel: () -> Unit,
    onOpenAssistant: () -> Unit,
    onOpenSubscription: () -> Unit,
    onOpenAbout: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Crossfade(targetState = page, modifier = modifier.fillMaxSize(), label = "settings") { shown ->
        Column(modifier = Modifier.fillMaxSize().imePadding()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 24.dp).heightIn(min = 72.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = stringResource(UiR.string.back))
                }
                Text(
                    text = stringResource(
                        when (shown) {
                            SettingsPage.LIST -> R.string.settings
                            SettingsPage.CITY -> R.string.default_city
                            SettingsPage.ABOUT -> R.string.about
                        }
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(start = 4.dp),
                )
            }
            when (shown) {
                SettingsPage.LIST -> SettingsList(
                    cityState, language, theme, weatherModel, assistant, subscription, version,
                    onOpenCity, onOpenLanguage, onOpenTheme, onOpenModel, onOpenAssistant, onOpenSubscription, onOpenAbout,
                )
                SettingsPage.CITY -> CitySettings(cityState, onCityEvent, onAskLocation, Modifier.weight(1f))
                SettingsPage.ABOUT -> AboutPage(version)
            }
        }
    }
}

@Composable
private fun SettingsList(
    cityState: CityUIState,
    language: AppLanguage?,
    theme: AppTheme?,
    weatherModel: WeatherModel?,
    assistant: AssistantConsent,
    subscription: SubscriptionPlan,
    version: AppVersion,
    onOpenCity: () -> Unit,
    onOpenLanguage: () -> Unit,
    onOpenTheme: () -> Unit,
    onOpenModel: () -> Unit,
    onOpenAssistant: () -> Unit,
    onOpenSubscription: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    val detected = cityState.detectedCity
    val city = cityState.savedCity ?: when {
        !cityState.hasLocationPermission -> stringResource(R.string.not_set)
        detected != null -> stringResource(R.string.my_location_in, detected)
        else -> stringResource(R.string.my_location)
    }
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        SettingsRow(onClick = onOpenCity) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = stringResource(R.string.default_city), style = MaterialTheme.typography.bodyLarge)
                SettingsValue(city, Modifier.padding(top = 4.dp))
            }
        }
        SettingsChoice(stringResource(R.string.language), stringResource(language.label), onOpenLanguage)
        SettingsChoice(stringResource(R.string.theme), stringResource(theme.label), onOpenTheme)
        if (weatherModel != null) {
            SettingsChoice(stringResource(ModelR.string.weather_model), stringResource(weatherModel.label), onOpenModel)
        }
        if (assistant != AssistantConsent.LOADING && assistant != AssistantConsent.UNAVAILABLE) {
            SettingsChoice(stringResource(R.string.ai_assistant), stringResource(assistant.label), onOpenAssistant)
        }
        val subscriptionValue = when {
            subscription.isActive -> stringResource(R.string.subscription_active)
            assistant.showsAssistant -> subscription.price
            else -> null
        }
        if (subscriptionValue != null) {
            SettingsChoice(stringResource(R.string.subscription), subscriptionValue, onOpenSubscription)
        }
        SettingsChoice(stringResource(R.string.about), version.name, onOpenAbout)
    }
}

/** A setting with its current value next to it. */
@Composable
private fun SettingsChoice(title: String, value: String, onClick: () -> Unit) {
    SettingsRow(onClick = onClick) {
        Text(text = title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        SettingsValue(text = value, modifier = Modifier.padding(horizontal = 8.dp))
    }
}

@Composable
internal fun SettingsRow(onClick: () -> Unit, content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        content()
        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null)
    }
    HorizontalDivider(modifier = Modifier.padding(horizontal = 24.dp))
}

@Composable
private fun SettingsValue(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

@Composable
private fun CitySettings(
    state: CityUIState,
    onEvent: (CityUIEvent) -> Unit,
    onAskLocation: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(horizontal = 24.dp)) {
        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Text(
                text = stringResource(R.string.default_city_text),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp, bottom = 32.dp),
            )
            CitySelection(state, onEvent, onAskLocation)
        }
        val checking = state.check == CityCheck.CHECKING
        Button(
            onClick = { onEvent(CityUIEvent.OnSave) },
            enabled = state.hasChoice && !checking,
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).heightIn(min = 56.dp),
        ) {
            Text(stringResource(if (checking) R.string.checking else R.string.save))
        }
    }
}

private class SettingsPreviewProvider : PreviewParameterProvider<Pair<SettingsPage, CityUIState>> {
    private val location = CityUIState(hasLocationPermission = true, detectedCity = "Tirana")
    private val states = listOf(
        "List" to (SettingsPage.LIST to location),
        "City from location" to (SettingsPage.CITY to location),
        "City not found" to (SettingsPage.CITY to location.copy(text = "Osloo", useLocation = false, check = CityCheck.NOT_FOUND)),
        "About" to (SettingsPage.ABOUT to location),
        "City without location" to (SettingsPage.CITY to CityUIState(locationDenied = true)),
    )
    override val values = states.asSequence().map { it.second }
    override fun getDisplayName(index: Int): String? = states.getOrNull(index)?.first
}

@PreviewLightDark
@Composable
private fun SettingsUIScreenPreview(
    @PreviewParameter(SettingsPreviewProvider::class) preview: Pair<SettingsPage, CityUIState>,
) {
    WeatherPreviewTheme {
        SettingsUIScreen(
            page = preview.first,
            cityState = preview.second,
            language = null,
            theme = null,
            weatherModel = WeatherModel.ECMWF,
            assistant = AssistantConsent.AGREED,
            subscription = SubscriptionPlan(price = "€0.99 a month", isActive = false, open = {}),
            version = AppVersion(name = "1.0.0", build = 1),
            onCityEvent = {},
            onAskLocation = {},
            onOpenCity = {},
            onOpenLanguage = {},
            onOpenTheme = {},
            onOpenModel = {},
            onOpenAssistant = {},
            onOpenSubscription = {},
            onOpenAbout = {},
            onBack = {},
        )
    }
}
