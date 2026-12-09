package presentation.routes

import io.ktor.server.application.Application
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import presentation.controllers.UserController

fun Route.userRoutes(controller: UserController) {
    route("/users") {
        get("default") {
            controller.createDefaultUser(call)
        }
    }
}