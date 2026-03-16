package presentation.routes

import application.services.ai.LearningPathOrchestrator
import application.dto.request.ai.GoalAnalyzeRequest
import domain.services.LearningPathBuilder
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.aiRoutes(orchestrator: LearningPathBuilder) {

    post("/api/ai/analyze-goal") {
        val request = call.receive<GoalAnalyzeRequest>()
        val result = orchestrator.build(
            request.goalText
        )

        call.respond(result)
    }
}

