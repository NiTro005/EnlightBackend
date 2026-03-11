package AIPrompt

import AIPrompt.prompts.INSTRUCTION_GENERATOR_PROMPT
import dto.InstructionGeneratorResponse
import kotlinx.serialization.json.Json

class InstructionGenerator(
    private val client: OpenRouterClient
) {

    suspend fun generate(qoJson: String): InstructionGeneratorResponse {

        val rawJson = client.chat(
            systemPrompt = INSTRUCTION_GENERATOR_PROMPT,
            userMessage = qoJson
        )

        println("RAW AI RESPONSE: $rawJson")  // просьба не удалять пока

        return Json.decodeFromString(rawJson)
    }
}