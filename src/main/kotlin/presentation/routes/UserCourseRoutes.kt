package presentation.routes

import io.ktor.server.routing.*
import presentation.controllers.UserCoursesController

fun Route.userCourseRoutes(controller: UserCoursesController) {

    route("/users/{userId}") {

        route("/recommendation") {
            get {
                controller.getRecommendations(call)
            }
        }

        route("/courses") {

            get {
                controller.getUserCourses(call)
            }

            route("/{courseId}") {

                post("/enroll") {
                    controller.enrollOnCourse(call)
                }

                delete("/enroll") {
                    controller.unenrollOnCourse(call)
                }

                patch("/status") {
                    controller.updateCourseStatus(call)
                }

                route("/modules") {

                    get {
                        controller.getUserCourseModules(call)
                    }

                    patch("/{moduleId}/status") {
                        controller.updateUserCourseModules(call)
                    }
                }
            }
        }
    }
}