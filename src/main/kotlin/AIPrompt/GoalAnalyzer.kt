package AIPrompt

import AIPrompt.prompts.GOAL_ANALYZER_PROMPT
import dto.GoalAnalyzeResponse
import kotlinx.serialization.json.Json

class GoalAnalyzer(
    private val client: OpenRouterClient
) {

    suspend fun analyze(goalText: String): GoalAnalyzeResponse {
        val rawJson = client.chat(
            systemPrompt = GOAL_ANALYZER_PROMPT,
            userMessage = goalText
        )

        println("RAW AI RESPONSE: $rawJson")  //  <- просьба не удалять пока, необходимо

        return Json.decodeFromString(rawJson)
    }
}