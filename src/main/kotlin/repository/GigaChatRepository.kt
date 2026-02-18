package repository
import io.ktor.client.statement.*
import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.bodyAsText
import io.ktor.http.*
import kotlinx.serialization.json.Json
import models.*

// контракт
interface GigaChatRepository {
    suspend fun generateCourse(userGoal: String): AICourseStructure
}

// Реализация
class GigaChatRepositoryImpl(
    private val client: HttpClient,
    private val apiUrl: String,
    private val accessToken: String
) : GigaChatRepository {

    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun generateCourse(userGoal: String): AICourseStructure {
        val systemPrompt = """
Ты - эксперт по созданию образовательных курсов.
Создай курс в JSON формате БЕЗ дополнительного текста.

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
      "theory": "Текст теории",
      "videoLinks": ["https://rutube.ru/..."]
    }
  ]
}
    """.trimIndent()

        val messages = listOf(
            GigaChatMessage(role = "system", content = systemPrompt),
            GigaChatMessage(role = "user", content = "Создай курс: $userGoal")
        )

        val request = GigaChatRequest(messages = messages)

        println("Отправляем запрос к GigaChat API ")

        val httpResponse: HttpResponse = client.post("$apiUrl/chat/completions") {
            bearerAuth(accessToken)
            contentType(ContentType.Application.Json)
            setBody(request)
        }

        val rawResponse = httpResponse.bodyAsText()
        println("GigaChat API Response (status ${httpResponse.status}):")
        println(rawResponse)
        println("=== END ===")

        if (httpResponse.status != HttpStatusCode.OK) {
            throw Exception("GigaChat API ошибка: ${httpResponse.status} - $rawResponse")
        }

        val response: GigaChatResponse = json.decodeFromString(rawResponse)

        val aiResponse = response.choices.firstOrNull()?.message?.content
            ?: throw Exception("Пустой ответ от GigaChat")

        return json.decodeFromString<AICourseStructure>(aiResponse)
    }

}

