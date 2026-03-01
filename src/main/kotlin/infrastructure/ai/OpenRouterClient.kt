package infrastructure.ai

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import infrastructure.ai.dto.GoalAnalyzeResponse
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*

private const val GOAL_ANALYZER_PROMPT = """
Ты — Goal Analyzer.
Твоя задача:
1. Проанализировать цель пользователя
2. Определить тему
3. Разбить её на логические подцели
4. Вернуть ТОЛЬКО JSON без пояснений

Формат ответа:
{
  "goal_type": "",
  "topic": "",
  "difficulty": "",
  "subtopics": []
}
"""

class OpenRouterClient(
    private val apiKey: String,
    private val model: String
) {

    private val client = HttpClient(CIO)

    suspend fun analyzeGoal(goalText: String): GoalAnalyzeResponse {
        val response: HttpResponse = client.post(
            "https://openrouter.ai/api/v1/chat/completions"
        ) {
            contentType(ContentType.Application.Json)
            header(HttpHeaders.Authorization, "Bearer $apiKey")
            header("HTTP-Referer", "http://localhost")
            header("X-Title", "AI Learning Service")

            setBody(
                mapOf(
                    "model" to model,
                    "messages" to listOf(
                        mapOf("role" to "system", "content" to GOAL_ANALYZER_PROMPT),
                        mapOf("role" to "user", "content" to goalText)
                    ),
                    "temperature" to 0.2
                )
            )
        }

        val rawBody = response.bodyAsText()
        val body: Map<String, Any> = jacksonObjectMapper().readValue(rawBody)

        val message = ((body["choices"] as List<*>)[0] as Map<*, *>)["message"] as Map<*, *>
        val jsonText = message["content"] as String

        return jacksonObjectMapper().readValue(jsonText)
    }
}