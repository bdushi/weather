package al.bruno.assistant.data

import al.bruno.assistant.data.di.assistantServer
import al.bruno.assistant.data.network.model.AskRequest
import al.bruno.assistant.data.repository.AssistantRepositoryImpl
import al.bruno.assistant.domain.model.AssistantConsent
import al.bruno.assistant.domain.model.AssistantError
import al.bruno.assistant.domain.model.AssistantQuestion
import al.bruno.assistant.domain.model.AssistantReply
import al.bruno.assistant.domain.model.AssistantTurn
import al.bruno.assistant.domain.repository.AssistantPass
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.utils.io.ByteChannel
import io.ktor.utils.io.writeStringUtf8
import java.io.IOException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class AssistantRepositoryTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val sent = mutableListOf<Pair<String, JsonObject>>()
    private val question = AssistantQuestion("Hike?", "12 degrees", "sq", listOf(AssistantTurn("Run?", "Yes")), source = "gfs")
    private val json = Json { ignoreUnknownKeys = true }
    private val config = AssistantConfig(app = "weather", url = "https://example.com")

    private fun repository(
        body: String?,
        status: HttpStatusCode = HttpStatusCode.OK,
        type: String = "application/x-ndjson",
        pass: AssistantPass? = null,
    ): AssistantRepositoryImpl {
        val client = HttpClient(MockEngine { request ->
            sent += request.url.toString() to Json.parseToJsonElement(request.body.toByteArray().decodeToString()).jsonObject
            respond(body ?: throw IOException("offline"), status, headersOf(HttpHeaders.ContentType, type))
        }) { assistantServer(config.url, json) }
        val store = PreferenceDataStoreFactory.create { folder.newFolder().resolve("assistant.preferences_pb") }
        return AssistantRepositoryImpl(AssistantDataSource(client), config, store, pass)
    }

    @Test
    fun `the answer arrives in pieces`() = runTest {
        val replies = repository("{\"text\":\"Po, \"}\n{\"text\":\"shko\"}\n{\"done\":true}\n").askWithConsent()
        assertEquals(listOf(AssistantReply.Text("Po, "), AssistantReply.Text("shko"), AssistantReply.Done), replies)
    }

    @Test
    fun `a piece is there before the answer is complete`() = runTest {
        val body = ByteChannel(autoFlush = true)
        val client = HttpClient(MockEngine { respond(body, headers = headersOf(HttpHeaders.ContentType, "application/x-ndjson")) }) {
            assistantServer(config.url, json)
        }
        body.writeStringUtf8("{\"text\":\"Po\"}\n")
        val first = AssistantDataSource(client).ask(AskRequest("weather", "id", "sq", "12 degrees", "Hike?", emptyList())).first()
        assertEquals("Po", first.text)
    }

    @Test
    fun `what comes with the answer is passed on as it is`() = runTest {
        val replies = repository("{\"data\":{\"place\":\"Korab\"}}\n{\"text\":\"Po\"}\n{\"done\":true}").askWithConsent()
        assertEquals(listOf(AssistantReply.Data("{\"place\":\"Korab\"}"), AssistantReply.Text("Po"), AssistantReply.Done), replies)
    }

    @Test
    fun `the server gets what it expects, always with the same random id`() = runTest {
        val repository = repository("{\"done\":true}")
        repeat(2) { repository.askWithConsent() }
        val (url, json) = sent.first()
        assertEquals("https://example.com/v1/ask", url)
        assertEquals(setOf("app", "installId", "language", "context", "question", "history", "source"), json.keys)
        assertTrue(json.getValue("installId").jsonPrimitive.content.matches(Regex("[0-9a-f-]{36}")))
        assertEquals(sent.first(), sent.last())
    }

    @Test
    fun `the subscription goes along with a question`() = runTest {
        repository("{\"done\":true}", pass = { "token" }).askWithConsent()
        assertEquals("token", sent.single().second.getValue("subscription").jsonPrimitive.content)
    }

    @Test
    fun `why the server refuses is told apart`() = runTest {
        val errors = listOf(AssistantError.DAILY_LIMIT, AssistantError.MONTHLY_LIMIT, AssistantError.BUSY, AssistantError.PAUSED)
        val replies = errors.map {
            repository("{\"error\":\"${it.name.lowercase()}\"}", HttpStatusCode.TooManyRequests, "application/json").askWithConsent()
        }
        assertEquals(errors.map { listOf(AssistantReply.Failed(it)) }, replies)
    }

    @Test
    fun `a question about something else is refused instead of answered`() = runTest {
        assertEquals(listOf(AssistantReply.Failed(AssistantError.OFF_TOPIC)), repository("{\"error\":\"off_topic\"}\n").askWithConsent())
    }

    @Test
    fun `no connection is a failure`() = runTest {
        assertEquals(listOf(AssistantReply.Failed(AssistantError.OTHER)), repository(null).askWithConsent())
    }

    @Test
    fun `a page instead of an answer is a failure`() = runTest {
        val replies = repository("<html>", HttpStatusCode.BadGateway, "text/html").askWithConsent()
        assertEquals(listOf(AssistantReply.Failed(AssistantError.OTHER)), replies)
    }

    @Test
    fun `an answer that stops early is a failure`() = runTest {
        val replies = repository("{\"text\":\"Po\"}\n").askWithConsent()
        assertEquals(listOf(AssistantReply.Text("Po"), AssistantReply.Failed(AssistantError.OTHER)), replies)
    }

    private suspend fun AssistantRepositoryImpl.askWithConsent(): List<AssistantReply> {
        setConsent(true)
        return ask(question).toList()
    }

    @Test
    fun `the answer about the consent is remembered, and can change`() = runTest {
        val repository = repository("")
        assertEquals(AssistantConsent.UNDECIDED, repository.consent.first())
        repository.setConsent(true)
        assertEquals(AssistantConsent.AGREED, repository.consent.first())
        repository.setConsent(false)
        assertEquals(AssistantConsent.REFUSED, repository.consent.first())
    }

    @Test
    fun `nothing is sent without consent`() = runTest {
        val repository = repository("{\"done\":true}")
        val undecided = repository.ask(question).toList()
        repository.setConsent(false)
        val refused = repository.ask(question).toList()
        assertEquals(List(2) { listOf(AssistantReply.Failed(AssistantError.OTHER)) }, listOf(undecided, refused))
        assertTrue(sent.isEmpty())
    }
}
