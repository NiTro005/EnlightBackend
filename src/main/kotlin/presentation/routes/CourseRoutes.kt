package presentation.routes

import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route
import presentation.controllers.CourseController

fun Route.coursesRoutes(controller: CourseController) {
    route("/courses") {
        get {
            controller.getAllCourses(call)
        }

        get("/filter") {
            controller.getCoursesWithFilters(call)
        }

        route("/{id}") {
            delete {
                controller.deleteCourse(call)
            }
            get {
                controller.getCourse(call)
            }
            get("/modules") {
                controller.getCourseModules(call)
            }
            put("/like") {
                controller.likeCourse(call)
            }
        }

        put("/type") {
            controller.addCourseType(call)
        }
    }
}