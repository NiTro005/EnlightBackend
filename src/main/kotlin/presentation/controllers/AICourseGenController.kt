package presentation.controllers

import application.dto.request.ai.GoalAnalyzeRequest
import application.mappers.toCourseResponse
import domain.service.AiCourseGenerateService
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.receive
import io.ktor.server.response.respond

class AICourseGenController(
    private val aiCourseGenService: AiCourseGenerateService
) {
    suspend fun courseGeneration(call: ApplicationCall) {
        val request = call.receive<GoalAnalyzeRequest>()
        val result = aiCourseGenService.generateCourse(request.goalText)
        call.respond(HttpStatusCode.Created, result.toCourseResponse())
    }
}