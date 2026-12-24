package al.bruno.weather.core.analytics

/** Identifies one analytics backend, e.g. `ServiceId("Firebase")`. */
data class ServiceId(val name: String)

/**
 * Which of the installed services something is sent to. Services that aren't installed are skipped.
 *
 * - [Default]: The services installed as default, see [AnalyticsBuilder.service].
 * - [All]: Every service.
 */
sealed interface SendTo {
    data object Default : SendTo

    data object All : SendTo

    class Only internal constructor(val services: Set<ServiceId>) : SendTo

    class AllExcept internal constructor(val services: Set<ServiceId>) : SendTo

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
 *
 * @property name The name sent to analytics services (each service may rename it, see
 *   [EventConfigurator.service]).
 * @property sendTo The services that get this event.
 * @property configuration Declares the event's properties with the DSL.
 */
interface Event {
    val name: String

    val sendTo: SendTo
        get() = SendTo.Default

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

/**
 * Declares the properties of an event.
 *
 * - [set]: A property with a fixed value.
 * - [require]: A property whose value must come from a fixed property or a provider; the event fails without it.
 * - [optional]: A property sent only if a fixed property or a provider has a value for it.
 */
@AnalyticsDsl
interface PropertyConfigurator {
    fun set(name: String, value: String)

    fun set(name: String, value: Number) = set(name, value.toString())
    fun set(name: String, value: Boolean) = set(name, value.toString())

    fun require(name: String)

    fun optional(name: String)
}

/** Overrides for one service: extra properties, or a different event name. */
@AnalyticsDsl
interface EventConfigurator : PropertyConfigurator {
    fun service(serviceId: ServiceId, configuration: ServiceSpecificEventConfigurator.() -> Unit)
}

/** Renames the event for this service only. */
@AnalyticsDsl
interface ServiceSpecificEventConfigurator : PropertyConfigurator {
    fun name(transformer: (String) -> String)
}
