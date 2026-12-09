package presentation.controllers

import application.dto.request.EnrollRequest
import application.dto.request.UpdateCourseStatusRequest
import application.dto.request.UpdateModuleStatusRequest
import application.mappers.toCourseResponse
import application.mappers.toListUserCourseWithProgressResponse
import application.mappers.toListUserModuleResponse
import domain.model.user.UserModule
import domain.service.EnrollService
import domain.service.ModuleProgressService
import domain.service.UserCourseService
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import presentation.controllers.extansion.getIntParam

class UserCoursesController(
    private val userCourseService: UserCourseService,
    private val enrollService: EnrollService,
    private val moduleProgressService: ModuleProgressService
) {
    suspend fun enrollOnCourse(call: ApplicationCall) {
        val courseId = call.getIntParam("courseId")
        val userId = call.getIntParam("userId")
        enrollService.enroll(courseId, userId)
        call.respond(HttpStatusCode.NoContent)
    }

    suspend fun unenrollOnCourse(call: ApplicationCall) {
        val courseId = call.getIntParam("courseId")
        val userId = call.getIntParam("userId")
        enrollService.unenroll(courseId, userId)
        call.respond(HttpStatusCode.NoContent)
    }

    suspend fun getUserCourses(call: ApplicationCall) {
        val id = call.getIntParam("userId")
        val courses = userCourseService.getUserCourses(id)
        call.respond(HttpStatusCode.OK, courses.toListUserCourseWithProgressResponse())
    }

    suspend fun getUserCourseModules(call: ApplicationCall) {
        val courseId = call.getIntParam("courseId")
        val userId = call.getIntParam("userId")
        val modules = userCourseService.getAllUserCourseModules(courseId, userId)
        call.respond(HttpStatusCode.OK, modules.toListUserModuleResponse())
    }

    suspend fun getRecommendations(call: ApplicationCall) {
        val userId = call.getIntParam("userId")
        val recommendations = userCourseService.getRecommendations(userId)
        call.respond(HttpStatusCode.OK, recommendations.map { it.toCourseResponse() })
    }

    suspend fun updateCourseStatus(call: ApplicationCall) {
        val request: UpdateCourseStatusRequest = call.receive()
        userCourseService.updateUserCourse(request)
        call.respond(HttpStatusCode.NoContent)
    }

    suspend fun updateUserCourseModules(call: ApplicationCall) {
        val request: UpdateModuleStatusRequest = call.receive()
        moduleProgressService.updateStatus(request)
        call.respond(HttpStatusCode.NoContent)
    }
}