package al.bruno.weather.data

import al.bruno.weather.data.di.giveUpSoon
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GiveUpSoonTest {

    private var requests = 0

    private fun client(unanswered: Int) = HttpClient(
        MockEngine {
            requests++
            if (requests <= unanswered) awaitCancellation()
            respond("answer")
        }
    ) { giveUpSoon(timeoutMillis = 200) }

    @Test
    fun `a request that is never answered is sent again`() = runBlocking {
        assertEquals("answer", client(unanswered = 1).get("/").bodyAsText())
        assertEquals(2, requests)
    }

    @Test
    fun `after the second one it fails`() = runBlocking {
        assertTrue(runCatching { client(unanswered = 5).get("/") }.isFailure)
        assertEquals(2, requests)
    }
}
