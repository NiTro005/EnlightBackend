package config.di

import application.LearningPathOrchestrator
import domain.services.LearningPathBuilder
import presentation.controllers.AICourseGenController
import presentation.controllers.CourseController
import presentation.controllers.UserController
import presentation.controllers.UserCoursesController

data class AppContainer(
    val userController: UserController,
    val courseController: CourseController,
    val userCourseController: UserCoursesController,
    val aiCourseGenController: AICourseGenController
)
