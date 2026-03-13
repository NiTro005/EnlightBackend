package application.services

import dto.GoalAnalyzeResponse
import dto.InstructionGeneratorResponse
import dto.QueryOptimizerResponse
import infrastructure.repository.prompt.AIVerifier
import infrastructure.repository.prompt.GoalAnalyzer
import infrastructure.repository.prompt.InstructionGenerator
import infrastructure.repository.prompt.QueryOptimizer
import kotlinx.serialization.json.Json

class LearningPathOrchestrator(
    private val goalAnalyzer: GoalAnalyzer,
    private val queryOptimizer: QueryOptimizer,
    private val instructionGenerator: InstructionGenerator,
    private val aiVerifier: AIVerifier
) {

    suspend fun buildLearningPath(userGoal: String): InstructionGeneratorResponse {
        val agResponse = runAGWithVerification(userGoal)
        val qoResponse = runQOWithVerification(agResponse)
        val igResponse = runIGWithVerification(agResponse, qoResponse)

        return igResponse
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
                resultJson = Json.Default.encodeToString(result),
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

            val agJson = Json.Default.encodeToString(agResponse)
            val qoResponse = try {
                queryOptimizer.optimize(agJson)
            } catch (e: Exception) {
                println("QO parse error: ${e.message}")
                continue
            }

            val verification = aiVerifier.verify(
                userGoal = agResponse.topic,
                moduleName = "QueryOptimizer",
                resultJson = Json.Default.encodeToString(qoResponse),
                criteria = """
            Проверить только следующее:

            1. Ответ соответствует теме пользователя.
            2. Тема в ответе совпадает или логически связана с: "${agResponse.topic}".
            3. Подтемы (subtopics) относятся к этой теме и не выходят за её рамки.
            4. Нет тем, которые противоречат основной теме.
            5. ${agResponse.description} хранится более подробной запрос к нашей теме.

            Если всё соответствует теме — вернуть PASS.
            Если нет — вернуть FAIL и указать причину.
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

    private suspend fun runIGWithVerification(agResponse: GoalAnalyzeResponse, qoResponse: QueryOptimizerResponse): InstructionGeneratorResponse {
        var attempt = 0
        val maxAttempts = 3

        while (attempt < maxAttempts) {
            attempt++
            println("InstructionGenerator attempt $attempt")

            val qoJson = Json.Default.encodeToString(qoResponse)
            val igResponse = try {
                instructionGenerator.generate(qoJson)
            } catch (e: Exception) {
                println("IG parse error: ${e.message}")
                continue
            }

            val verification = aiVerifier.verify(
                userGoal = agResponse.topic, // проверяем, что шаги соответствуют теме
                moduleName = "InstructionGenerator",
                resultJson = Json.Default.encodeToString(igResponse),
                criteria = """
                Проверить только следующее:

                1. Шаги обучения соответствуют теме: "${agResponse.topic}".
                2. Шаги понятны и логично структурированы.
                3. Нет инструкций, выходящих за рамки темы.
                
                Если всё ок — PASS, иначе FAIL с объяснением.
            """.trimIndent()
            )

            println("IG Verifier status: ${verification.status}")

            if (verification.status == "PASS") {
                println("InstructionGenerator approved")
                return igResponse
            } else {
                println("InstructionGenerator failed: ${verification.reason}")
                println("Required fixes: ${verification.required_fixes}")
            }
        }

        error("InstructionGenerator failed after $maxAttempts attempts")
    }
}