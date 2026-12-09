package presentation.routes

import application.LearningPathOrchestrator
import application.dto.request.ai.GoalAnalyzeRequest
import domain.services.LearningPathBuilder
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import presentation.controllers.AICourseGenController

fun Route.aiRoutes(aiCourseGenController: AICourseGenController) {

    post("/api/ai/analyze-goal") {
        aiCourseGenController.courseGeneration(call)
    }
}

