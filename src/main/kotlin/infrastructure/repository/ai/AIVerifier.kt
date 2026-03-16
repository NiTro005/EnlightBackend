package infrastructure.repository.ai

import infrastructure.aiPrompt.AI_VERIFIER_PROMPT
import application.dto.response.ai.VerifierResult
import config.OpenRouterClient
import kotlinx.serialization.json.Json
import org.slf4j.Logger
import org.slf4j.LoggerFactory

class AIVerifier(
    private val client: OpenRouterClient
) {

    private val log: Logger = LoggerFactory.getLogger(GoalAnalyzer::class.java)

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

        log.info("RAW AI VERIFIER RESPONSE: $rawJson") // не удаляем

        return Json.Default.decodeFromString(rawJson)
    }
}