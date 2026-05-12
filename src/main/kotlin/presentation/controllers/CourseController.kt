package presentation.controllers

import application.dto.request.CourseTypeRequest
import application.dto.request.CoursesFiltersRequest
import application.mappers.toCourseResponse
import application.mappers.toModuleResponse
import application.mappers.toTypeResponse
import domain.service.CourseService
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import presentation.controllers.extansion.getIntParam

class CourseController(
    private val courseService: CourseService
) {

    suspend fun addCourseType(call: ApplicationCall) {
        val request: CourseTypeRequest = call.receive()

        val type = courseService.addCourseType(request)

        call.respond(HttpStatusCode.Created, type.toTypeResponse())
    }


    suspend fun deleteCourse(call: ApplicationCall) {
        val id = call.getIntParam("id")

        courseService.deleteCourse(id)

        call.respond(HttpStatusCode.NoContent)
    }

    suspend fun getCourse(call: ApplicationCall) {
        val id = call.getIntParam("id")

        val course = courseService.getCourse(id)

        call.respond(HttpStatusCode.OK, course.toCourseResponse())
    }

    suspend fun getAllCourses(call: ApplicationCall) {
        val limit = call.request.queryParameters["limit"]?.toIntOrNull() ?: 20

        val courses = courseService.getAllCourses(limit)

        call.respond(HttpStatusCode.OK,courses.map { it.toCourseResponse() })
    }

    suspend fun getCoursesWithFilters(call: ApplicationCall) {
        val query = call.request.queryParameters["query"]
        val typeIdRaw = call.request.queryParameters["typeId"]
        val typeId = when {
            typeIdRaw == null -> null
            else -> typeIdRaw.toIntOrNull() ?: throw IllegalArgumentException("typeId must be a valid integer")
        }
        val difficulty = call.request.queryParameters["difficulty"]
        val limit = call.request.queryParameters["limit"]?.toIntOrNull() ?: 20
        val courses = courseService.getByFilters(
            query = query,
            typeId = typeId,
            difficulty = difficulty,
            limit = limit
        )
        call.respond(HttpStatusCode.OK, courses.map { it.toCourseResponse() })
    }

    suspend fun getCourseModules(call: ApplicationCall) {
        val id = call.getIntParam("id")

        val modules = courseService.getAllCourseModules(id)

        call.respond(HttpStatusCode.OK, modules.map { it.toModuleResponse() })
    }

    suspend fun likeCourse(call: ApplicationCall) {
        val id = call.getIntParam("id")
        courseService.likeCourse(id)
        call.respond(HttpStatusCode.NoContent)
    }
}