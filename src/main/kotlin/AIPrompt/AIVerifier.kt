package AIPrompt

import AIPrompt.prompts.AI_VERIFIER_PROMPT
import dto.VerifierResult
import kotlinx.serialization.json.Json

class AIVerifier(
    private val client: OpenRouterClient
) {

    suspend fun verify(
        userGoal: String,
        moduleName: String,
        resultJson: String,
        criteria: String
    ): VerifierResult {

        val userMessage = """
Цель пользователя:
$userGoal

Проверяемый AI-модуль:
$moduleName

Критерии выполнения:
$criteria

Результат работы AI:
$resultJson
""".trimIndent()

        val rawJson = client.chat(
            systemPrompt = AI_VERIFIER_PROMPT,
            userMessage = userMessage
        )

        println("RAW AI VERIFIER RESPONSE: $rawJson") // не удаляем

        return Json.decodeFromString(rawJson)
    }
}