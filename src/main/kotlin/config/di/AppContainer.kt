package config.di

import application.services.ai.LearningPathOrchestrator
import domain.services.LearningPathBuilder
import presentation.controllers.CourseController
import presentation.controllers.UserController
import presentation.controllers.UserCoursesController

data class AppContainer(
    val userController: UserController,
    val courseController: CourseController,
    val userCourseController: UserCoursesController,
    val orchestrator: LearningPathBuilder
)
