import infrastructure.repository.prompt.GoalAnalyzer

import application.services.LearningPathOrchestrator
import dto.GoalAnalyzeRequest
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.aiRoutes(orchestrator: LearningPathOrchestrator) {

    post("/api/ai/analyze-goal") {
        val request = call.receive<GoalAnalyzeRequest>()
        val result = orchestrator.buildLearningPath(
            request.goalText
        )

        call.respond(result)
    }
}

