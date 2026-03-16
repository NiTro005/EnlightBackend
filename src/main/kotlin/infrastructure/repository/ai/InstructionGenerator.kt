package infrastructure.repository.ai

import infrastructure.aiPrompt.INSTRUCTION_GENERATOR_PROMPT
import application.dto.response.ai.InstructionGeneratorResponse
import config.OpenRouterClient
import kotlinx.serialization.json.Json
import org.slf4j.Logger
import org.slf4j.LoggerFactory

class InstructionGenerator(
    private val client: OpenRouterClient
) {

    private val log: Logger = LoggerFactory.getLogger(GoalAnalyzer::class.java)

    suspend fun generate(qoJson: String): InstructionGeneratorResponse {

        val rawJson = client.chat(
            systemPrompt = INSTRUCTION_GENERATOR_PROMPT,
            userMessage = qoJson
        )

        log.info("RAW AI RESPONSE: $rawJson")

        return Json.Default.decodeFromString(rawJson)
    }
}