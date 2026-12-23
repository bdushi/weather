package al.bruno.weather.core.analytics.provider

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class FirebaseParametersTest {

    @Test
    fun `valid events are sent as they are`() {
        val properties = mapOf("app_version" to "1.0.0", "build_type" to "release")
        assertEquals(properties, firebaseParameters("app_open", properties))
    }

    @Test
    fun `long values are cut off`() {
        assertEquals(mapOf("text" to "a".repeat(100)), firebaseParameters("event", mapOf("text" to "a".repeat(101))))
    }

    @Test
    fun `names Firebase would drop are refused`() {
        for (name in listOf("", "1event", "my-event", "my event", "firebase_event", "google_event", "ga_event", "a".repeat(41))) {
            assertThrows(name, IllegalArgumentException::class.java) { firebaseParameters(name, emptyMap()) }
            assertThrows(name, IllegalArgumentException::class.java) { firebaseParameters("event", mapOf(name to "value")) }
        }
        firebaseParameters("a".repeat(40), emptyMap())
    }

    @Test
    fun `more than 25 properties are refused`() {
        fun properties(count: Int) = (1..count).associate { "p$it" to "value" }
        assertEquals(25, firebaseParameters("event", properties(25)).size)
        assertThrows(IllegalArgumentException::class.java) { firebaseParameters("event", properties(26)) }
    }
}
