package al.bruno.weather.core.analytics

/** Identifies one analytics backend, e.g. `ServiceId("Firebase")`. */
data class ServiceId(val name: String)

/** Which of the installed services something is sent to. Services that aren't installed are skipped. */
sealed interface SendTo {
    /** The services installed as default, see [AnalyticsBuilder.service]. */
    data object Default : SendTo

    /** Every service. */
    data object All : SendTo

    data class Only internal constructor(val services: Set<ServiceId>) : SendTo

    data class AllExcept internal constructor(val services: Set<ServiceId>) : SendTo

    companion object {
        fun only(first: ServiceId, vararg more: ServiceId): SendTo = Only(setOf(first, *more))

        fun allExcept(first: ServiceId, vararg more: ServiceId): SendTo = AllExcept(setOf(first, *more))
    }
}

@DslMarker
annotation class AnalyticsDsl

typealias EventConfiguration = EventConfigurator.() -> Unit

/**
 * An analytics event. Implement it for reusable events, or create one inline with [event].
 *
 * ```
 * data class CitySearched(val city: String) : Event {
 *     override val name = "city_searched"
 *     override val configuration: EventConfiguration = {
 *         set("city", city)
 *         require("app_version")              // filled in by a properties provider
 *         service(AMPLITUDE) { name { "weather_$it" } }
 *     }
 * }
 * ```
 */
interface Event {
    /** The name sent to analytics services (each service may rename it, see [EventConfigurator.service]). */
    val name: String

    /** The services that get this event. */
    val sendTo: SendTo
        get() = SendTo.Default

    /** Declares the event's properties with the DSL. */
    val configuration: EventConfiguration
        get() = {}
}

/** Creates an event inline: `event("retry_tapped") { set("screen", "weather") }`. */
fun event(
    name: String,
    sendTo: SendTo = SendTo.Default,
    configuration: EventConfiguration = {},
): Event = InlineEvent(name, sendTo, configuration)

private class InlineEvent(
    override val name: String,
    override val sendTo: SendTo,
    override val configuration: EventConfiguration,
) : Event {
    override fun toString() = "Event($name)"
}

@AnalyticsDsl
interface PropertyConfigurator {
    /** A property with a fixed value. */
    fun set(name: String, value: String)

    fun set(name: String, value: Number) = set(name, value.toString())
    fun set(name: String, value: Boolean) = set(name, value.toString())

    /** A property whose value must come from a fixed property or a provider; the event fails without it. */
    fun require(name: String)

    /** A property sent only if a fixed property or a provider has a value for it. */
    fun optional(name: String)
}

@AnalyticsDsl
interface EventConfigurator : PropertyConfigurator {
    /** Overrides for one service: extra properties, or a different event name. */
    fun service(serviceId: ServiceId, configuration: ServiceSpecificEventConfigurator.() -> Unit)
}

@AnalyticsDsl
interface ServiceSpecificEventConfigurator : PropertyConfigurator {
    /** Renames the event for this service only. */
    fun name(transformer: (String) -> String)
}
