package AIPrompt.prompts

import AIPrompt.AIVerifier
import AIPrompt.GoalAnalyzer
import AIPrompt.QueryOptimizer
import dto.GoalAnalyzeResponse
import dto.QueryOptimizerResponse
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class LearningPathOrchestrator(
    private val goalAnalyzer: GoalAnalyzer,
    private val queryOptimizer: QueryOptimizer,
    private val aiVerifier: AIVerifier
) {

    suspend fun buildLearningPath(userGoal: String): QueryOptimizerResponse {
        val agResponse = runAGWithVerification(userGoal)
        val qoResponse = runQOWithVerification(agResponse)

        return qoResponse
    }

    private suspend fun runAGWithVerification(userGoal: String): GoalAnalyzeResponse {
        var attempt = 0
        val maxAttempts = 3

        while (attempt < maxAttempts) {
            attempt++
            println("GoalAnalyzer attempt $attempt")

            val result = goalAnalyzer.analyze(userGoal)

            val verification = aiVerifier.verify(
                userGoal = userGoal,
                moduleName = "GoalAnalyzer",
                resultJson = Json.encodeToString(result),
                criteria = """
                - Определена тема
                - Заполнено описание курса
                - Избрана категория
                - Указана сложность
                """.trimIndent()
            )

            println("AG Verifier status: ${verification.status}")

            if (verification.status == "PASS") {
                println("GoalAnalyzer approved")
                return result
            } else {
                println("GoalAnalyzer failed: ${verification.reason}")
                println("Required fixes: ${verification.required_fixes}")
            }
        }

        error("GoalAnalyzer failed after $maxAttempts attempts")
    }

    private suspend fun runQOWithVerification(agResponse: GoalAnalyzeResponse): QueryOptimizerResponse {
        var attempt = 0
        val maxAttempts = 3

        while (attempt < maxAttempts) {
            attempt++
            println("QueryOptimizer attempt $attempt")

            val agJson = Json.encodeToString(agResponse)
            val qoResponse = queryOptimizer.optimize(agJson)

            val verification = aiVerifier.verify(
                userGoal = agResponse.topic,
                moduleName = "QueryOptimizer",
                resultJson = Json.encodeToString(qoResponse),
                criteria = """
                - Заполнен endpoint
                - Указан метод запроса (POST)
                - Проверены заголовки
            """.trimIndent()
            )

            println("QO Verifier status: ${verification.status}")

            if (verification.status == "PASS") {
                println("QueryOptimizer approved")
                return qoResponse
            } else {
                println("QueryOptimizer failed: ${verification.reason}")
                println("Required fixes: ${verification.required_fixes}")
            }
        }

        error("QueryOptimizer failed after $maxAttempts attempts")
    }
}