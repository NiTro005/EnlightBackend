package config

import infrastructure.repository.prompt.GoalAnalyzer
import infrastructure.repository.prompt.AIVerifier
import infrastructure.repository.prompt.InstructionGenerator
import infrastructure.repository.prompt.QueryOptimizer
import application.services.LearningPathOrchestrator
import aiRoutes
import io.ktor.http.ContentType
import io.ktor.server.application.Application
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing

fun Application.configureRouting() {

    val openRouterClient = OpenRouterClient(
        apiKey = System.getenv("OPENROUTER_API_KEY")
            ?: error("OPENROUTER_API_KEY not set"),
        model = "openai/gpt-4o-mini"
    )

    val goalAnalyzer = GoalAnalyzer(openRouterClient)
    val queryOptimizer = QueryOptimizer(openRouterClient)
    val aiVerifier = AIVerifier(openRouterClient)
    val instructionGenerator = InstructionGenerator(openRouterClient)

    val orchestrator = LearningPathOrchestrator(
        goalAnalyzer = goalAnalyzer,
        queryOptimizer = queryOptimizer,
        instructionGenerator = instructionGenerator,
        aiVerifier = aiVerifier
    )

    routing {
        get("/") {
            call.respondText("HELLO WORLD!", contentType = ContentType.Text.Plain)
        }

        aiRoutes(orchestrator)
    }
}