package al.bruno.assistant.data.di

import al.bruno.assistant.data.serialization.JsonLinesConverter
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/**
 * Sends every request to the server at [url], with its body as [json].
 *
 * An answer comes as JSON lines. A refusal is plain JSON, which is read the same way, as a single line.
 */
internal fun HttpClientConfig<*>.assistantServer(url: String, json: Json) {
    defaultRequest {
        url(url)
        contentType(ContentType.Application.Json)
    }
    install(ContentNegotiation) {
        val lines = JsonLinesConverter(json)
        register(JsonLinesConverter.ContentType, lines)
        register(ContentType.Application.Json, lines)
        json(json)
    }
}
