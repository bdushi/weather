package al.bruno.weather.core.common

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test

class OrElseTest {

    @Test
    fun `returns the block result when it succeeds`() = runTest {
        assertEquals("Tirana", orElse("fallback") { "Tirana" })
    }

    @Test
    fun `returns the fallback when the block fails`() = runTest {
        assertEquals("fallback", orElse("fallback") { error("boom") })
    }

    @Test
    fun `rethrows cancellation`() = runTest {
        val cancellation = CancellationException("cancelled")
        try {
            orElse(Unit) { throw cancellation }
        } catch (e: CancellationException) {
            assertEquals("cancelled", e.message)
            return@runTest
        }
        fail("Cancellation was swallowed")
    }
}
