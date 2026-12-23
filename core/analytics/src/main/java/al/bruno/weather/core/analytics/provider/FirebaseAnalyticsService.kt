package al.bruno.weather.core.analytics.provider

import al.bruno.weather.core.analytics.GenericAnalyticsService
import al.bruno.weather.core.analytics.ServiceId
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import org.koin.core.annotation.Single

/** Sends events to Firebase Analytics. */
@Single(createdAtStart = false)
class FirebaseAnalyticsService(private val firebase: FirebaseAnalytics) : GenericAnalyticsService() {

    override val id: ServiceId = ID

    override fun sendEvent(name: String, properties: Map<String, String>) {
        val parameters = firebaseParameters(name, properties)
        firebase.logEvent(name, Bundle().apply { parameters.forEach { (key, value) -> putString(key, value) } })
    }

    override fun setUserProperty(name: String, value: String) =
        firebase.setUserProperty(name, value.take(MAX_USER_PROPERTY_LENGTH))

    override fun setUserId(id: String) = firebase.setUserId(id)

    companion object {
        val ID = ServiceId("Firebase")
    }
}

private const val MAX_PARAMETERS = 25
private const val MAX_VALUE_LENGTH = 100
private const val MAX_USER_PROPERTY_LENGTH = 36
private val ValidName = Regex("(?!firebase_|google_|ga_)[a-zA-Z][a-zA-Z0-9_]{0,39}")

/**
 * [properties] as Firebase accepts them, with long values cut off.
 *
 * @throws IllegalArgumentException for names or counts Firebase would drop without telling the app
 */
internal fun firebaseParameters(event: String, properties: Map<String, String>): Map<String, String> {
    require(ValidName.matches(event)) { "Firebase doesn't accept the event name '$event'" }
    require(properties.size <= MAX_PARAMETERS) { "Firebase accepts $MAX_PARAMETERS properties, '$event' has ${properties.size}" }
    properties.keys.forEach { require(ValidName.matches(it)) { "Firebase doesn't accept the property name '$it' of '$event'" } }
    return properties.mapValues { (_, value) -> value.take(MAX_VALUE_LENGTH) }
}
