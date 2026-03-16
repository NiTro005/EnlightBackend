package config

import infrastructure.repository.ai.GoalAnalyzer
import infrastructure.repository.ai.AIVerifier
import infrastructure.repository.ai.InstructionGenerator
import infrastructure.repository.ai.QueryOptimizer
import application.services.ai.LearningPathOrchestrator
import config.di.AppContainer
import io.ktor.http.ContentType
import io.ktor.server.application.Application
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import presentation.routes.aiRoutes
import presentation.routes.coursesRoutes
import presentation.routes.userCourseRoutes
import presentation.routes.userRoutes

fun Application.configureRouting(container: AppContainer) {
    routing {

        userRoutes(container.userController)
        coursesRoutes(container.courseController)
        userCourseRoutes(container.userCourseController)
        aiRoutes(container.orchestrator)
       
        get("/") {
            call.respondText("HELLO WORLD!", contentType = ContentType.Text.Plain)
        }
    }
}