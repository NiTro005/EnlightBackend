package config.di

import presentation.controllers.CourseController
import presentation.controllers.UserController
import presentation.controllers.UserCoursesController

data class AppContainer(
    val userController: UserController,
    val courseController: CourseController,
    val userCourseController: UserCoursesController
)
