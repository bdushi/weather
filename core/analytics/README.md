# core:analytics

DSL-style analytics, built on the logging DSL in `core:logging` (re-exported, so depending on `core:analytics` is enough). Only the `provider` package uses Koin and the providers' SDKs; the app wires them up in `app/.../di/AnalyticsModule.kt` (a Koin `@Configuration` module, discovered automatically).

## Logging (`core:logging`)

```kotlin
val logging = logging {
    minLevel = LogLevel.DEBUG
    sink(LogcatSink)              // add more sinks: file, crash reporter...
}
private val log = logging.logger("Weather")

log.d { "Loaded $city" }          // the lambda runs only if DEBUG is enabled
log.e(error) { "Fetch failed" }
```

## Analytics (`core:analytics`)

Set up once:

```kotlin
val analytics = buildAnalytics {
    logging = appLogging
    service(firebase, isDefault = true)
    service(amplitude)                                   // any number of services
    properties("app_version") { mapOf("app_version" to BuildConfig.VERSION_NAME) }
    logEvents()                                          // log every sent event at DEBUG
    history(InMemoryAnalyticsHistory())                  // keep recent events, e.g. for a debug screen
    redaction { !BuildConfig.DEBUG }
}
```

Send events inline:

```kotlin
analytics("retry_tapped") { set("screen", "weather") }
```

Or define reusable ones:

```kotlin
data class CitySearched(val city: String) : Event {
    override val name = "city_searched"
    override val configuration: EventConfiguration = {
        set("city", city)                  // fixed value
        require("app_version")             // from setProperties() or a provider; the event fails without it
        optional("user_tier")              // sent only if something provides it
        service(AMPLITUDE) {               // overrides for one backend
            name { "weather_$it" }
            set("source", "search_bar")
        }
    }
}
analytics(CitySearched("Paris"))
```

### Choosing the providers

Events go to the default provider, which is Firebase in this app's release builds. An event can choose others. Datadog is only an example here, it isn't installed:

```kotlin
analytics("retry_tapped")                                                 // Firebase (default)
analytics("retry_tapped", SendTo.All)                                     // every provider
analytics("retry_tapped", SendTo.allExcept(FirebaseAnalyticsService.ID))  // all except this one
analytics("retry_tapped", SendTo.only(DatadogAnalyticsService.ID)) {      // only Datadog
    set("screen", "weather")
}
```

Reusable events override `sendTo`, and `setUserProperty` and `setUserId` take it too. More than one service can be the default. If none is, all of them are. Services that aren't installed are skipped, so in debug builds, which only install the log, `SendTo.only(FirebaseAnalyticsService.ID)` sends nothing.

### Events in this app

Each feature has its events in one sealed class, so a name or property is written only once and can't be mistyped: `analytics(OnboardingAnalyticsEvent.Finished)`. Properties with a fixed set of values use an enum.

| Event | Properties | Defined in |
|---|---|---|
| `app_open` | `app_version`, `build_type` | `AppAnalytics.kt` |
| `screen_view` | `screen_name`: `weather`, `settings`, `choose_city` | `AppAnalytics.kt` |
| `onboarding_started`, `onboarding_finished` | | `OnboardingAnalytics.kt` |
| `onboarding_location_answered` | `granted` | `OnboardingAnalytics.kt` |
| `city_searched`, `recent_search_opened`, `recent_search_deleted`, `retry_tapped` | | `WeatherAnalytics.kt` |
| `temperature_style_changed` | `style`: `large`, `compact` | `WeatherAnalytics.kt` |
| `weather_loaded` | `place`: `city`, `location` | `WeatherAnalytics.kt` |
| `weather_failed` | `reason`: `city_not_found`, `other` | `WeatherAnalytics.kt` |
| `location_unavailable` | | `WeatherAnalytics.kt` |
| `default_city_chosen` | `type`: `city`, `location` | `CityAnalytics.kt` |
| `default_city_not_found`, `default_city_location_denied` | | `CityAnalytics.kt` |
| `language_changed` | `language`: a language code, or `phone` | `LanguageAnalytics.kt` |
| `theme_changed` | `theme`: `light`, `dark` or `phone` | `ThemeAnalytics.kt` |
| `weather_model_changed` | `model`: `ecmwf`, `gfs`, `icon`, `met_office` | `WeatherModelAnalytics.kt` |
| `assistant_consent_given`, `assistant_consent_refused`, `assistant_asked`, `assistant_answered` | | `AssistantAnalytics.kt` |
| `assistant_failed` | `reason`: `daily_limit`, `monthly_limit`, `busy`, `off_topic`, `paused`, `other` | `AssistantAnalytics.kt` |
| `subscription_opened` | `from`: `onboarding`, `limit`, `settings` | `SubscriptionAnalytics.kt` |
| `subscription_ended` | `from`; `result`: `bought`, `pending`, `canceled`, `failed` | `SubscriptionAnalytics.kt` |

**Never send a city, coordinates or an error's text**: they can tell where someone is. On screens with a reducer, the reducer asks for an event with a `Track` command, so analytics only runs when there is something to send.

### How an event is resolved

For each service the event goes to:

1. The **name** is the event name, renamed by that service's `name { }` if present.
2. **`set`** values are used as is. A service-specific value overrides the shared one.
3. **`require` / `optional`** values come from `setProperties(...)` first, then from the properties provider that declares the name. Each provider is asked at most once per event, and keys it didn't declare are dropped.
4. A missing `require` value fails the event *for that service*: it's logged at ERROR and recorded with an error, and the other services still send.
5. The service sends it, blanking `redactedProperties` while `redaction { }` returns true.
6. **Interceptors** (`logEvents()`, `history(...)`, `intercept { }`) see the result, including failures.

`logEvent` never throws: a broken event configuration, provider, service or interceptor is logged instead.

### Adding a provider

Everything that knows a provider's SDK is in the `provider` package. The rest of the module must not import from it.

1. Add the SDK to `build.gradle.kts`, as `implementation`.
2. Provide its client in `AnalyticsProvidersModule`.
3. Write the service:

```kotlin
@Single(createdAtStart = false)
class DatadogAnalyticsService(private val datadog: RumMonitor) :
    GenericAnalyticsService(redactedProperties = setOf("email")) {
    override val id = ID
    override fun sendEvent(name: String, properties: Map<String, String>) = ...

    companion object {
        val ID = ServiceId("Datadog")
    }
}
```

4. Inject it into the app's `AnalyticsModule` and install it with `service(...)`. Without `isDefault = true` it only gets the events that ask for it. Debug builds have their own list there.

## Where this came from

The event DSL (`set` / `require` / `optional` / `service { name { } }`), the providers, the per-service routing and the interceptors follow the design of an analytics module from an older project, previously kept in `analytics_dev/` for reference (removed now that its ideas are carried over; it is still in git history). Changes from that version:

| Old (`analytics_dev`) | Here |
|---|---|
| Hilt `@Inject`/`@Provides`, and separate dev/release modules | A `buildAnalytics { }` builder. The app decides what to install per build type |
| Timber | Our own `logging { }` DSL with lazy messages and pluggable sinks |
| Firebase, AppsFlyer and GTM baked in | Provider-agnostic `AnalyticsService`, with the providers in their own package |
| `EventLoggingInterceptor` logged only *failed* events (the condition was inverted) | `LoggingInterceptor` logs sent events. Failures are logged once, at ERROR |
| Errors stored `e.stackTrace` (prints an array reference) | Errors store the exception message |
| Mutable fixed properties and an unbounded history list, not thread-safe | `ConcurrentHashMap` and a bounded, synchronized `InMemoryAnalyticsHistory` |
| A service throwing could crash the caller | Each service, the event configuration and each interceptor is isolated. `logEvent` never throws |
| `SearchHistoryUseCase` interface + impl | An `AnalyticsHistory.search(query, services)` extension |
| iGaming-specific events and models (bonuses, BankID, limits...) | Not carried over |
