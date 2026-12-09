package presentation.controllers

import application.mappers.toUserResponse
import domain.service.UserService
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.response.respond

class UserController(
    private val userService: UserService
) {
    suspend fun createDefaultUser(call: ApplicationCall) {
        val user = userService.setDefaultUser()
        call.respond(HttpStatusCode.Created, user.toUserResponse())
    }
}