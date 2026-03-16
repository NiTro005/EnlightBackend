package config.di

import application.services.course.CourseServiceImpl
import application.services.user.EnrollServiceImpl
import application.services.user.ModuleProgressServiceImpl
import application.services.user.UserCourseServiceImpl
import application.services.user.UserServiceImpl
import infrastructure.repository.course.CourseRepositoryImpl
import infrastructure.repository.course.CourseTypeRepositoryImpl
import infrastructure.repository.course.ModuleRepositoryImpl
import infrastructure.repository.user.ModuleProgressRepositoryImpl
import infrastructure.repository.user.UserCourseRepositoryImpl
import infrastructure.repository.user.UserRepositoryImpl
import io.ktor.server.application.Application
import presentation.controllers.CourseController
import presentation.controllers.UserController
import presentation.controllers.UserCoursesController


fun configureDependencies(): AppContainer {
    val userRepository = UserRepositoryImpl()
    val courseRepository = CourseRepositoryImpl()
    val userCourseRepository = UserCourseRepositoryImpl()
    val moduleRepository = ModuleRepositoryImpl()
    val moduleProgressRepository = ModuleProgressRepositoryImpl()
    val courseTypeRepository = CourseTypeRepositoryImpl()

    val courseService = CourseServiceImpl(
        courseRepository = courseRepository,
        courseTypeRepository = courseTypeRepository,
        userCourseRepository = userCourseRepository,
        moduleRepository = moduleRepository
    )

    val userService = UserServiceImpl(
        userRepository = userRepository,
    )

    val userCourseService = UserCourseServiceImpl(
        userCourseRepository = userCourseRepository,
        moduleProgressRepository = moduleProgressRepository
    )

    val moduleProgressService = ModuleProgressServiceImpl(
        moduleProgressRepository = moduleProgressRepository
    )

    val enrollService = EnrollServiceImpl(
        userCourseRepository = userCourseRepository
    )

    return AppContainer(
        userController = UserController(
            userService = userService
        ),
        courseController = CourseController(
            courseService = courseService
        ),
        userCourseController = UserCoursesController(
            userCourseService = userCourseService,
            enrollService = enrollService,
            moduleProgressService = moduleProgressService
        )
    )

}