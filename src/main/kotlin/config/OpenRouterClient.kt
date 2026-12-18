
package config

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.cio.CIO
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.json
import io.ktor.client.plugins.contentnegotiation.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*

@Serializable
data class ChatMessage(
    val role: String,
    val content: String
)

@Serializable
data class ChatRequest(
    val model: String,
    val messages: List<ChatMessage>,
    val temperature: Double = 0.2
)

class OpenRouterClient(
    private val apiKey: String,
    private val model: String
) {

    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(
                Json {
                    prettyPrint = true
                    isLenient = true
                    ignoreUnknownKeys = true
                }
            )
        }

        engine {
            requestTimeout = 180_000
        }
    }

    suspend fun chat(
        systemPrompt: String,
        userMessage: String
    ): String {

        val body = ChatRequest(
            model = model,
            messages = listOf(
                ChatMessage("system", systemPrompt),
                ChatMessage("user", userMessage)
            )
        )

        val response: HttpResponse = client.post(
            "https://openrouter.ai/api/v1/chat/completions"
        ) {
            contentType(ContentType.Application.Json)
            header(HttpHeaders.Authorization, "Bearer $apiKey")
            setBody(body)
        }

        val responseText = response.bodyAsText()

        // Проверяем HTTP-статус.
        if (!response.status.isSuccess()) {
            throw IllegalStateException(
                "OpenRouter HTTP error: ${response.status.value}. " +
                        "Response: ${responseText.take(3000)}"
            )
        }

        // Разбираем JSON.
        val json = try {
            Json.parseToJsonElement(responseText).jsonObject
        } catch (e: Exception) {
            throw IllegalStateException(
                "OpenRouter returned invalid JSON: ${responseText.take(3000)}",
                e
            )
        }

        // Проверяем наличие choices.
        val choices = json["choices"]?.jsonArray

        if (choices.isNullOrEmpty()) {
            val error = json["error"]?.toString()

            throw IllegalStateException(
                "OpenRouter response does not contain choices. " +
                        "Error: ${error ?: responseText.take(3000)}"
            )
        }

        // Получаем первое сообщение.
        val message = choices.firstOrNull()
            ?.jsonObject
            ?.get("message")
            ?.jsonObject

        if (message == null) {
            throw IllegalStateException(
                "OpenRouter response does not contain message: " +
                        responseText.take(3000)
            )
        }

        // Получаем содержимое сообщения.
        val content = message["content"]
            ?.jsonPrimitive
            ?.contentOrNull

        if (content.isNullOrBlank()) {
            throw IllegalStateException(
                "OpenRouter returned empty content. Response: " +
                        responseText.take(3000)
            )
        }

        return content
    }
}
