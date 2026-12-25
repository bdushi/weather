package al.bruno.assistant.data.serialization

import io.ktor.http.ContentType
import io.ktor.http.content.OutgoingContent
import io.ktor.serialization.ContentConverter
import io.ktor.util.reflect.TypeInfo
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.charsets.Charset
import io.ktor.utils.io.readLine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer

/**
 * Reads a response with one JSON object per line as a [Flow], which emits each object as soon as its line arrives.
 * Leaves every other type, and all requests, to the next converter.
 *
 * Collect the flow while the response is open, inside `execute`.
 */
internal class JsonLinesConverter(private val json: Json) : ContentConverter {
    override suspend fun serialize(
        contentType: ContentType,
        charset: Charset,
        typeInfo: TypeInfo,
        value: Any?,
    ): OutgoingContent? = null

    override suspend fun deserialize(charset: Charset, typeInfo: TypeInfo, content: ByteReadChannel): Any? {
        if (typeInfo.type != Flow::class) return null
        val type = typeInfo.kotlinType?.arguments?.single()?.type ?: return null
        val serializer = json.serializersModule.serializer(type)
        return flow {
            while (true) {
                val line = content.readLine() ?: break
                if (line.isNotBlank()) emit(json.decodeFromString(serializer, line))
            }
        }
    }

    companion object {
        val ContentType = ContentType("application", "x-ndjson")
    }
}
