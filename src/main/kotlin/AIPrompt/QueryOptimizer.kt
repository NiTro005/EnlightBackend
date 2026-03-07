package AIPrompt

import AIPrompt.prompts.QUERY_OPTIMIZER_PROMPT
import dto.QueryOptimizerResponse
import kotlinx.serialization.json.Json

class QueryOptimizer(
    private val client: OpenRouterClient
) {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun optimize(userGoal: String): QueryOptimizerResponse {
        val rawJson = client.chat(
            systemPrompt = QUERY_OPTIMIZER_PROMPT,
            userMessage = userGoal
        )

        println("RAW AI RESPONSE: $rawJson") // <- оставить для отладки

        return json.decodeFromString(rawJson)
    }
}