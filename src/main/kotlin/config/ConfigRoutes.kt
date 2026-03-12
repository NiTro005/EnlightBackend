package config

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
    routing {

        userRoutes(container.userController)
        coursesRoutes(container.courseController)
        userCourseRoutes(container.userCourseController)

        get("/") {
            call.respondText("HELLO WORLD!", contentType = ContentType.Text.Plain)
        }
    }
}