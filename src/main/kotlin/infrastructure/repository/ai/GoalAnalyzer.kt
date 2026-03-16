package infrastructure.repository.ai

import infrastructure.aiPrompt.GOAL_ANALYZER_PROMPT
import application.dto.response.ai.GoalAnalyzeResponse
import config.OpenRouterClient
import kotlinx.serialization.json.Json
import org.slf4j.Logger
import org.slf4j.LoggerFactory

class GoalAnalyzer(
    private val client: OpenRouterClient
) {

    private val log: Logger = LoggerFactory.getLogger(GoalAnalyzer::class.java)

    suspend fun analyze(goalText: String): GoalAnalyzeResponse {

        val rawJson = client.chat(
            systemPrompt = GOAL_ANALYZER_PROMPT,
            userMessage = goalText
        )

        log.info("RAW AI RESPONSE: {}", rawJson)

        return Json.Default.decodeFromString(rawJson)
    }
}