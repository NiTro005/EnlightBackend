package infrastructure.repository.prompt

import AIPrompt.QUERY_OPTIMIZER_PROMPT
import config.OpenRouterClient
import dto.QueryOptimizerResponse
import kotlinx.serialization.json.Json
import org.slf4j.Logger
import org.slf4j.LoggerFactory

class QueryOptimizer(
    private val client: OpenRouterClient
) {
    private val log: Logger = LoggerFactory.getLogger(GoalAnalyzer::class.java)

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun optimize(userGoal: String): QueryOptimizerResponse {
        val rawJson = client.chat(
            systemPrompt = QUERY_OPTIMIZER_PROMPT,
            userMessage = userGoal
        )

        log.info("RAW AI RESPONSE: $rawJson") // <- оставить для отладки

        return json.decodeFromString(rawJson)
    }
}