package presentation.controllers

import application.dto.request.EnrollRequest
import application.dto.request.UserCourseDataRequest
import application.mappers.toResponse
import domain.model.course.Course
import domain.service.EnrollService
import domain.service.UserCourseService
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import presentation.controllers.extansion.getIntParam

class UserCoursesController(
    private val userCourseService: UserCourseService,
    private val enrollService: EnrollService
) {
    suspend fun enrollOnCourse(call: ApplicationCall) {
        val request: EnrollRequest = call.receive()
        enrollService.enroll(request)
        call.respond(HttpStatusCode.NoContent)
    }

    suspend fun unenrollOnCourse(call: ApplicationCall) {
        val request: EnrollRequest = call.receive()
        enrollService.unenroll(request)
        call.respond(HttpStatusCode.NoContent)
    }

    suspend fun getUserCourses(call: ApplicationCall) {
        val id = call.getIntParam("id")
        val courses = userCourseService.getUserCourses(id)
        call.respond(HttpStatusCode.OK, courses.toResponse())
    }

    suspend fun getUserCourseModules(call: ApplicationCall) {
        val request: UserCourseDataRequest = call.receive()
        val modules = userCourseService.getAllUserCourseModules(request)
        call.respond(HttpStatusCode.OK, modules.toResponse())
    }
}