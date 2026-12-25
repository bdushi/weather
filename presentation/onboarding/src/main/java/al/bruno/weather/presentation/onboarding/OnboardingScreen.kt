package al.bruno.weather.presentation.onboarding

import al.bruno.assistant.presentation.R as AssistantR
import al.bruno.assistant.domain.model.AssistantConsent
import al.bruno.assistant.presentation.AssistantConsentViewModel
import al.bruno.assistant.presentation.assistantNotice
import al.bruno.subscription.presentation.SubscriptionPlan
import al.bruno.subscription.presentation.subscriptionPlan
import al.bruno.weather.presentation.settings.city.CityCheck
import al.bruno.weather.presentation.settings.city.CityUIEffect
import al.bruno.weather.presentation.settings.city.CityUIEvent
import al.bruno.weather.presentation.settings.city.CityUIState
import al.bruno.weather.presentation.settings.city.CityViewModel
import al.bruno.weather.presentation.settings.rememberLocationPermission
import al.bruno.weather.presentation.ui.HandleEffects
import al.bruno.weather.presentation.ui.preview.WeatherPreviewTheme
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

/** - [ASSISTANT]: Left out when this build of the app has no assistant. */
private enum class OnboardingPage { WELCOME, TIME, ASSISTANT, LOCATION, CITY }

/** Shows the onboarding on the first start, and [content] once it is finished. */
@Composable
fun OnboardingRootScreen(
    modifier: Modifier = Modifier,
    viewModel: OnboardingViewModel = koinViewModel(),
    content: @Composable () -> Unit,
) {
    val showOnboarding by viewModel.showOnboarding.collectAsStateWithLifecycle()
    Crossfade(targetState = showOnboarding, label = "onboarding") { show ->
        when (show) {
            true -> Onboarding(onFinish = viewModel::finish, onLocationAnswered = viewModel::onLocationAnswered, modifier = modifier)
            false -> content()
            null -> Unit // Still reading: too short for a loading state
        }
    }
}

/** Connects the assistant's consent, the permission question and the city selection to [OnboardingUIScreen]. */
@Composable
private fun Onboarding(
    onFinish: () -> Unit,
    onLocationAnswered: (granted: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    cityViewModel: CityViewModel = koinViewModel(),
    assistantViewModel: AssistantConsentViewModel = koinViewModel(),
) {
    val assistant by assistantViewModel.consent.collectAsStateWithLifecycle()
    val cityState by cityViewModel.state.collectAsStateWithLifecycle()
    var locationAnswered by remember { mutableStateOf(false) }
    val permission = rememberLocationPermission { granted ->
        locationAnswered = true
        onLocationAnswered(granted)
    }
    // Asked again from the city selection, by picking "My location" there
    val cityPermission = rememberLocationPermission { granted ->
        cityViewModel.sendEvent(if (granted) CityUIEvent.OnUseLocation else CityUIEvent.LocationDenied)
    }
    LaunchedEffect(permission.granted) {
        cityViewModel.sendEvent(CityUIEvent.PermissionChanged(permission.granted))
    }
    HandleEffects(cityViewModel) { effect ->
        when (effect) {
            CityUIEffect.Saved -> onFinish()
        }
    }
    OnboardingUIScreen(
        hasLocationPermission = permission.granted,
        locationAnswered = locationAnswered,
        cityState = cityState,
        assistant = assistant,
        assistantNotice = assistantNotice(),
        subscription = subscriptionPlan(),
        onAnswerAssistant = assistantViewModel::answer,
        onCityEvent = cityViewModel::sendEvent,
        onUseLocation = {
            locationAnswered = false
            permission.request()
        },
        onAskLocationForCity = cityPermission.request,
        modifier = modifier,
    )
}

/**
 * Stateless onboarding, so it can be previewed.
 *
 * @param subscription Mentioned after the user turned the assistant on. The page stays for it, and the main button goes on.
 * @param locationAnswered The permission question was answered, either way: moves on to the city.
 */
@Composable
internal fun OnboardingUIScreen(
    hasLocationPermission: Boolean,
    locationAnswered: Boolean,
    cityState: CityUIState,
    assistant: AssistantConsent,
    assistantNotice: List<String>,
    subscription: SubscriptionPlan,
    onAnswerAssistant: (agreed: Boolean) -> Unit,
    onCityEvent: (CityUIEvent) -> Unit,
    onUseLocation: () -> Unit,
    onAskLocationForCity: () -> Unit,
    modifier: Modifier = Modifier,
    initialPage: Int = 0,
) {
    val pages = OnboardingPage.entries.filter { it != OnboardingPage.ASSISTANT || assistant != AssistantConsent.UNAVAILABLE }
    val pagerState = rememberPagerState(initialPage) { pages.size }
    val scope = rememberCoroutineScope()
    fun goTo(page: Int) {
        scope.launch { pagerState.animateScrollToPage(page) }
    }
    fun goTo(page: OnboardingPage) = goTo(pages.indexOf(page))
    val page = pages[pagerState.currentPage]
    val hasOffer = subscription.price != null
    val checking = cityState.check == CityCheck.CHECKING
    val focusManager = LocalFocusManager.current
    LaunchedEffect(locationAnswered) {
        if (locationAnswered) pagerState.animateScrollToPage(pages.indexOf(OnboardingPage.CITY))
    }
    LaunchedEffect(page) { if (page != OnboardingPage.CITY) focusManager.clearFocus() }

    BackHandler(enabled = pagerState.currentPage > 0) { goTo(pagerState.currentPage - 1) }

    Column(modifier = modifier.fillMaxSize().imePadding().padding(vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(start = 24.dp, end = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val number = pagerState.currentPage + 1
            val description = stringResource(R.string.page_of_description, number, pages.size)
            Text(
                text = stringResource(R.string.page_of, number, pages.size),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.semantics { contentDescription = description },
            )
            if (page < OnboardingPage.ASSISTANT) {
                TextButton(onClick = { goTo(OnboardingPage.LOCATION) }) { Text(stringResource(R.string.skip)) }
            }
        }
        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { index ->
            when (pages[index]) {
                OnboardingPage.WELCOME -> WelcomePage()
                OnboardingPage.TIME -> TimePage()
                OnboardingPage.ASSISTANT ->
                    AssistantPage(assistantNotice, plan = subscription.takeIf { hasOffer && assistant == AssistantConsent.AGREED })
                OnboardingPage.LOCATION -> LocationPage()
                OnboardingPage.CITY -> CityPage(cityState, onCityEvent, onAskLocationForCity)
            }
        }
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
            val askLocation = page == OnboardingPage.LOCATION && !hasLocationPermission
            val askConsent = page == OnboardingPage.ASSISTANT && assistant != AssistantConsent.AGREED
            // Above the main button, which stays in place
            if (askLocation || askConsent) {
                TextButton(
                    onClick = {
                        if (askConsent) onAnswerAssistant(false)
                        goTo(pagerState.currentPage + 1)
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.not_now))
                }
            }
            Button(
                onClick = {
                    when {
                        page == OnboardingPage.CITY -> onCityEvent(CityUIEvent.OnSave)
                        askLocation -> onUseLocation()
                        askConsent -> {
                            onAnswerAssistant(true)
                            if (!hasOffer) goTo(pagerState.currentPage + 1)
                        }
                        else -> goTo(pagerState.currentPage + 1)
                    }
                },
                // No way into the app without a default city
                enabled = !checking && (page != OnboardingPage.CITY || cityState.hasChoice),
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            ) {
                Text(
                    stringResource(
                        when {
                            checking -> R.string.checking
                            page == OnboardingPage.CITY -> R.string.start
                            askLocation -> R.string.use_location
                            askConsent -> AssistantR.string.assistant_agree
                            else -> R.string.next
                        }
                    )
                )
            }
        }
    }
}

/** Every page, and the city page before a city is chosen. */
private class OnboardingPreviewProvider : PreviewParameterProvider<Pair<OnboardingPage, CityUIState>> {
    private val located = CityUIState(hasLocationPermission = true, detectedCity = "Tirana")
    private val previews = OnboardingPage.entries.map { it.name to (it to located) } +
        ("CITY without a choice" to (OnboardingPage.CITY to CityUIState()))

    override val values = previews.asSequence().map { it.second }
    override fun getDisplayName(index: Int): String? = previews.getOrNull(index)?.first
}

@PreviewLightDark
@Composable
private fun OnboardingUIScreenPreview(
    @PreviewParameter(OnboardingPreviewProvider::class) preview: Pair<OnboardingPage, CityUIState>,
) {
    WeatherPreviewTheme {
        OnboardingUIScreen(
            hasLocationPermission = false,
            locationAnswered = false,
            cityState = preview.second,
            assistant = AssistantConsent.UNDECIDED,
            assistantNotice = listOf("Answers come from OpenAI.", "OpenAI may use them to train its models."),
            subscription = SubscriptionPlan(price = "€0.99 a month", isActive = false, open = {}),
            onAnswerAssistant = {},
            onCityEvent = {},
            onUseLocation = {},
            onAskLocationForCity = {},
            initialPage = preview.first.ordinal,
        )
    }
}
