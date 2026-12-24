package al.bruno.weather.core.analytics

import al.bruno.weather.core.logging.Logging
import java.util.concurrent.ConcurrentHashMap

/**
 * Entry point for sending analytics. Create one with [buildAnalytics].
 *
 * - [initialize]: Initializes every service. Call once, at app start.
 * - [logEvent]: Resolves [event] for each matching service and sends it. Never throws.
 * - [setProperties]: Values for `require`/`optional` properties that never change (app version, build type...).
 *   Existing keys are replaced.
 */
interface Analytics {
    fun initialize()

    fun logEvent(event: Event)

    fun setProperties(properties: Map<String, String>)

    fun setUserProperty(name: String, value: String, sendTo: SendTo = SendTo.Default)

    fun setUserId(id: String, sendTo: SendTo = SendTo.Default)
}

/**
 * Sends an event, to the default provider unless [sendTo] says otherwise.
 *
 * ```
 * analytics("retry_tapped")                                                 // Firebase (default)
 * analytics("retry_tapped", SendTo.All)                                     // every provider
 * analytics("retry_tapped", SendTo.allExcept(FirebaseAnalyticsService.ID))  // all except this one
 * analytics("retry_tapped", SendTo.only(DatadogAnalyticsService.ID)) {      // only Datadog
 *     set("screen", "weather")
 * }
 * ```
 *
 * Datadog is an example: a provider that isn't installed is skipped.
 */
operator fun Analytics.invoke(
    name: String,
    sendTo: SendTo = SendTo.Default,
    configuration: EventConfiguration = {},
) = logEvent(event(name, sendTo, configuration))

/** Sends a reusable event, to the providers in its [Event.sendTo]: `analytics(CitySearched("Paris"))`. */
operator fun Analytics.invoke(event: Event) = logEvent(event)

fun Analytics.logEvents(vararg events: Event) = events.forEach(::logEvent)

/**
 * Builds an [Analytics] instance.
 *
 * ```
 * val analytics = buildAnalytics {
 *     logging = appLogging
 *     service(LoggingAnalyticsService(appLogging))
 *     properties("app_version") { mapOf("app_version" to BuildConfig.VERSION_NAME) }
 *     logEvents()
 *     history(InMemoryAnalyticsHistory())
 *     redaction { !BuildConfig.DEBUG }
 * }
 * ```
 */
fun buildAnalytics(block: AnalyticsBuilder.() -> Unit): Analytics = AnalyticsBuilder().apply(block).build()

/**
 * Sets up [Analytics], see [buildAnalytics].
 *
 * - [service]: Installs a service. Any number can be installed. One with `isDefault` gets everything that
 *   doesn't choose its services with [SendTo]. Without any default service, all of them do.
 * - [logEvents]: Logs every sent event at DEBUG through [logging].
 * - [history]: Records every event (sent or failed) into [history].
 * - [redaction]: Whether services should strip personal data. Evaluated on every event; defaults to always.
 *
 * @property logging Used for the library's own error messages and for [logEvents].
 */
@AnalyticsDsl
class AnalyticsBuilder internal constructor() {
    var logging: Logging = Logging.NONE

    private val services = mutableListOf<AnalyticsService>()
    private val defaults = mutableSetOf<ServiceId>()
    private val providers = mutableListOf<PropertiesProvider>()
    private val interceptors = mutableListOf<() -> EventInterceptor>()
    private var redactionEnabled: () -> Boolean = { true }

    fun service(service: AnalyticsService, isDefault: Boolean = false) {
        services += service
        if (isDefault) defaults += service.id
    }

    fun properties(provider: PropertiesProvider) {
        providers += provider
    }

    fun properties(vararg names: String, values: () -> Map<String, String>) {
        providers += propertiesProvider(*names, values = values)
    }

    fun intercept(interceptor: EventInterceptor) {
        interceptors += { interceptor }
    }

    fun logEvents() {
        interceptors += { LoggingInterceptor(logging) }
    }

    fun history(history: AnalyticsHistory) {
        intercept(HistoryInterceptor(history))
    }

    fun redaction(enabled: () -> Boolean) {
        redactionEnabled = enabled
    }

    internal fun build(): Analytics {
        val ids = services.map { it.id }
        require(ids.size == ids.toSet().size) { "Two services share an id: $ids" }
        return DefaultAnalytics(
            services = services.toList(),
            defaults = defaults.ifEmpty { ids }.toSet(),
            providers = providers.toList(),
            interceptors = interceptors.map { it() },
            redactionEnabled = redactionEnabled,
            logging = logging,
        )
    }
}

/**
 * Sends each event to its services.
 *
 * - [provide]: Asks the provider that declares the property; drops keys it didn't declare.
 */
internal class DefaultAnalytics(
    private val services: List<AnalyticsService>,
    private val defaults: Set<ServiceId>,
    providers: List<PropertiesProvider>,
    private val interceptors: List<EventInterceptor>,
    private val redactionEnabled: () -> Boolean,
    logging: Logging,
) : Analytics {

    private val log = logging.logger("Analytics")
    private val fixedProperties = ConcurrentHashMap<String, String>()
    private val providerByProperty: Map<String, PropertiesProvider> = buildMap {
        for (provider in providers) {
            require(provider.providedProperties.isNotEmpty()) { "A properties provider must declare at least one property" }
            for (name in provider.providedProperties) {
                require(name.isNotBlank()) { "Provided property names must not be blank: ${provider.providedProperties}" }
                require(name !in this) { "More than one provider declares '$name'" }
                put(name, provider)
            }
        }
    }

    override fun initialize() = services.forEach { it.initialize() }

    override fun setProperties(properties: Map<String, String>) = fixedProperties.putAll(properties)

    override fun setUserProperty(name: String, value: String, sendTo: SendTo) =
        servicesFor(sendTo).forEach { it.setUserProperty(name, value) }

    override fun setUserId(id: String, sendTo: SendTo) = servicesFor(sendTo).forEach { it.setUserId(id) }

    private fun servicesFor(sendTo: SendTo): List<AnalyticsService> = services.filter {
        when (sendTo) {
            SendTo.Default -> it.id in defaults
            SendTo.All -> true
            is SendTo.Only -> it.id in sendTo.services
            is SendTo.AllExcept -> it.id !in sendTo.services
        }
    }

    override fun logEvent(event: Event) {
        val configurator = EventConfiguratorImpl(event.name, fixedProperties.toMap(), ::provide)
        try {
            event.configuration(configurator)
        } catch (e: Exception) {
            log.e(e) { "Event '${event.name}' has an invalid configuration" }
            return
        }

        val redact = redactionEnabled()
        for (service in servicesFor(event.sendTo)) {
            val name = configurator.buildName(service.id)
            var properties = emptyMap<String, String>()
            val error = try {
                properties = configurator.buildProperties(service.id)
                service.logEvent(name, properties, redact)
                null
            } catch (e: Exception) {
                log.e(e) { "Event '$name' was not sent to ${service.id.name}" }
                e.message ?: e::class.java.simpleName
            }
            val processed = ProcessedEvent(service.id, name, properties, error)
            interceptors.forEach { interceptor ->
                try {
                    interceptor.process(processed)
                } catch (e: Exception) {
                    log.e(e) { "Interceptor failed for event '$name'" }
                }
            }
        }
    }

    private fun provide(propertyName: String): Map<String, String> {
        val provider = providerByProperty[propertyName] ?: return emptyMap()
        val values = provider.provide()
        val undeclared = values.keys - provider.providedProperties
        if (undeclared.isNotEmpty()) {
            log.w { "Provider for ${provider.providedProperties} returned undeclared properties $undeclared; ignoring them" }
        }
        return values.filterKeys { it in provider.providedProperties }
    }
}
