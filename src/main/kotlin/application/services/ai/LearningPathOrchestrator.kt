package application.services.ai

import application.dto.response.ai.GoalAnalyzeResponse
import application.dto.response.ai.InstructionGeneratorResponse
import application.dto.response.ai.QueryOptimizerResponse
import domain.services.LearningPathBuilder
import infrastructure.repository.ai.AIVerifier
import infrastructure.repository.ai.GoalAnalyzer
import infrastructure.repository.ai.InstructionGenerator
import infrastructure.repository.ai.QueryOptimizer
import kotlinx.serialization.json.Json
import org.slf4j.LoggerFactory

class LearningPathOrchestrator(
    private val goalAnalyzer: GoalAnalyzer,
    private val queryOptimizer: QueryOptimizer,
    private val instructionGenerator: InstructionGenerator,
    private val aiVerifier: AIVerifier
) : LearningPathBuilder {

    private val log = LoggerFactory.getLogger(LearningPathOrchestrator::class.java)

    override suspend fun build(userGoal: String): InstructionGeneratorResponse {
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
            log.info("GoalAnalyzer attempt {}", attempt)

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

            log.info("AG Verifier status: {}", verification.status)

            if (verification.status == "PASS") {
                log.info("GoalAnalyzer approved")
                return result
            } else {
                log.warn("GoalAnalyzer failed: {}", verification.reason)
                log.warn("Required fixes: {}", verification.required_fixes)
            }
        }

        log.error("GoalAnalyzer failed after {} attempts", maxAttempts)
        error("GoalAnalyzer failed after $maxAttempts attempts")
    }

    private suspend fun runQOWithVerification(agResponse: GoalAnalyzeResponse): QueryOptimizerResponse {
        var attempt = 0
        val maxAttempts = 3

        while (attempt < maxAttempts) {
            attempt++
            log.info("QueryOptimizer attempt {}", attempt)

            val agJson = Json.Default.encodeToString(agResponse)

            val qoResponse = try {
                queryOptimizer.optimize(agJson)
            } catch (e: Exception) {
                log.error("QueryOptimizer parse error", e)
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

            log.info("QO Verifier status: {}", verification.status)

            if (verification.status == "PASS") {
                log.info("QueryOptimizer approved")
                return qoResponse
            } else {
                log.warn("QueryOptimizer failed: {}", verification.reason)
                log.warn("Required fixes: {}", verification.required_fixes)
            }
        }

        log.error("QueryOptimizer failed after {} attempts", maxAttempts)
        error("QueryOptimizer failed after $maxAttempts attempts")
    }

    private suspend fun runIGWithVerification(
        agResponse: GoalAnalyzeResponse,
        qoResponse: QueryOptimizerResponse
    ): InstructionGeneratorResponse {

        var attempt = 0
        val maxAttempts = 3

        while (attempt < maxAttempts) {
            attempt++
            log.info("InstructionGenerator attempt {}", attempt)

            val qoJson = Json.Default.encodeToString(qoResponse)

            val igResponse = try {
                instructionGenerator.generate(qoJson)
            } catch (e: Exception) {
                log.error("InstructionGenerator parse error on attempt {}", attempt, e)
                continue
            }

            val verification = aiVerifier.verify(
                userGoal = agResponse.topic,
                moduleName = "InstructionGenerator",
                resultJson = Json.Default.encodeToString(igResponse),
                criteria = """
                Проверить следующее:

                1. Поля JSON соответствуют структуре: title, description, modules[].title,
                   modules[].description, modules[].serialNumber, modules[].workHours,
                   modules[].practices[].type, modules[].practices[].serialNumber.
                2. serialNumber у модулей и практик начинается с 1 и идёт по порядку.
                3. workHours — положительное целое число.
                4. type у каждой практики — одно из: QUIZ, CODING_TASK, OPEN_QUESTION.
                5. Модули соответствуют теме: "${agResponse.topic}".
                6. Каждый модуль содержит хотя бы одну практику.

                Если всё ок — PASS, иначе FAIL с объяснением и списком required_fixes.
            """.trimIndent()
            )

            log.info("IG Verifier status: {}", verification.status)

            if (verification.status == "PASS") {
                log.info("InstructionGenerator approved on attempt {}", attempt)
                return igResponse
            } else {
                log.warn("InstructionGenerator failed on attempt {}: {}", attempt, verification.reason)
                log.warn("Required fixes: {}", verification.required_fixes)
            }
        }

        log.error("InstructionGenerator failed after {} attempts", maxAttempts)
        error("InstructionGenerator failed after $maxAttempts attempts")
    }
}