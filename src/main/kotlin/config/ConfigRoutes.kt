package config

import AIPrompt.GoalAnalyzer
import AIPrompt.OpenRouterClient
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

    routing() {
        get("/") {
            call.respondText("HELLO WORLD!", contentType = ContentType.Text.Plain)
        }
        aiRoutes(goalAnalyzer)
    }
}