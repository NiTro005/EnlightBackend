package config

import infrastructure.repository.prompt.GoalAnalyzer
import infrastructure.repository.prompt.AIVerifier
import infrastructure.repository.prompt.InstructionGenerator
import infrastructure.repository.prompt.QueryOptimizer
import application.services.LearningPathOrchestrator
import aiRoutes
import config.di.AppContainer
import io.ktor.http.ContentType
import io.ktor.server.application.Application
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import presentation.routes.coursesRoutes
import presentation.routes.userCourseRoutes
import presentation.routes.userRoutes

fun Application.configureRouting(container: AppContainer) {
    val openRouterClient = OpenRouterConfig.client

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

        userRoutes(container.userController)
        coursesRoutes(container.courseController)
        userCourseRoutes(container.userCourseController)
       
        get("/") {
            call.respondText("HELLO WORLD!", contentType = ContentType.Text.Plain)
        }

        aiRoutes(orchestrator)
    }
}