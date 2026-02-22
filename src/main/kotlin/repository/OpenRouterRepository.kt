package repository

import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import models.*

// DTO для OpenRouter
@Serializable
data class OpenRouterMessage(
    val role: String,
    val content: String
)

@Serializable
data class OpenRouterRequest(
    val model: String,
    val messages: List<OpenRouterMessage>,
    val temperature: Double = 0.7,
    val max_tokens: Int = 2048
)

@Serializable
data class OpenRouterChoice(
    val message: OpenRouterMessage
)

@Serializable
data class OpenRouterResponse(
    val choices: List<OpenRouterChoice>
)

interface OpenRouterRepository {
    suspend fun generateCourse(userGoal: String): AICourseStructure
}

class OpenRouterRepositoryImpl(
    private val client: HttpClient,
    private val apiKey: String,
    private val model: String = "stepfun/step-3.5-flash:free"
) : OpenRouterRepository {

    private val apiUrl = "https://openrouter.ai/api/v1"
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun generateCourse(userGoal: String): AICourseStructure {
        val systemPrompt = """
Ты - эксперт по созданию образовательных курсов.
Создай курс в JSON формате БЕЗ дополнительного текста, БЕЗ markdown-блоков (без ```json).
Формат:
{
  "title": "Название курса",
  "description": "Описание курса",
  "difficulty": "EASY",
  "modules": [
    {
      "title": "Модуль 1",
      "description": "Описание модуля",
      "workHours": 2,
      "theory": "Текст теории"
    }
  ]
}
        """.trimIndent()

        val request = OpenRouterRequest(
            model = model,
            messages = listOf(
                OpenRouterMessage(role = "system", content = systemPrompt),
                OpenRouterMessage(role = "user", content = "Создай курс: $userGoal")
            )
        )

        println("Отправляем запрос к OpenRouter API...")
        println("Используем API ключ: ${apiKey.take(10)}...")

        val httpResponse: HttpResponse = client.post("$apiUrl/chat/completions") {
            bearerAuth(apiKey)
            contentType(ContentType.Application.Json)
            header("HTTP-Referer", "https://enlight.app")
            setBody(request)
        }

        val rawResponse = httpResponse.bodyAsText()
        println("OpenRouter API Response (status ${httpResponse.status}):")
        println(rawResponse)
        println("=== END ===")

        if (httpResponse.status != HttpStatusCode.OK) {
            throw Exception("OpenRouter API ошибка: ${httpResponse.status} - $rawResponse")
        }

        val response: OpenRouterResponse = json.decodeFromString(rawResponse)
        val aiResponse = response.choices.firstOrNull()?.message?.content
            ?: throw Exception("Пустой ответ от OpenRouter")

        val cleanJson = aiResponse
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()

        return json.decodeFromString<AICourseStructure>(cleanJson)
    }
}