package al.bruno.weather

import al.bruno.weather.core.analytics.Event
import al.bruno.weather.core.analytics.EventConfiguration

/** Properties whose values `AnalyticsModule` provides, so any event can `require` them. */
internal object AppProperty {
    const val APP_VERSION = "app_version"
    const val BUILD_TYPE = "build_type"
}

/** The events of the app itself. */
internal sealed class AppAnalyticsEvent(override val name: String) : Event {

    data object AppOpened : AppAnalyticsEvent("app_open") {
        override val configuration: EventConfiguration = {
            require(AppProperty.APP_VERSION)
            require(AppProperty.BUILD_TYPE)
        }
    }

    data class ScreenViewed(val screen: Screen) : AppAnalyticsEvent("screen_view") {
        override val configuration: EventConfiguration = { set("screen_name", screen.analyticsName) }
    }
}
