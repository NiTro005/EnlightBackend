package config.di

import application.LearningPathOrchestrator
import application.services.ai.AiCourseGenerateServiceImpl
import application.services.course.CourseServiceImpl
import application.services.user.EnrollServiceImpl
import application.services.user.ModuleProgressServiceImpl
import application.services.user.UserCourseServiceImpl
import application.services.user.UserServiceImpl
import config.OpenRouterClient
import infrastructure.repository.ai.AIVerifier
import infrastructure.repository.ai.GoalAnalyzer
import infrastructure.repository.ai.InstructionGenerator
import infrastructure.repository.ai.QueryOptimizer
import infrastructure.repository.course.CourseRepositoryImpl
import infrastructure.repository.course.CourseTypeRepositoryImpl
import infrastructure.repository.course.ModuleRepositoryImpl
import infrastructure.repository.user.ModuleProgressRepositoryImpl
import infrastructure.repository.user.UserCourseRepositoryImpl
import infrastructure.repository.user.UserRepositoryImpl
import io.ktor.server.application.Application
import presentation.controllers.AICourseGenController
import presentation.controllers.CourseController
import presentation.controllers.UserController
import presentation.controllers.UserCoursesController


fun configureDependencies(openRouterClient: OpenRouterClient): AppContainer {
    val userRepository = UserRepositoryImpl()
    val courseRepository = CourseRepositoryImpl()
    val userCourseRepository = UserCourseRepositoryImpl()
    val moduleRepository = ModuleRepositoryImpl()
    val moduleProgressRepository = ModuleProgressRepositoryImpl()
    val courseTypeRepository = CourseTypeRepositoryImpl()

    val goalAnalyzer = GoalAnalyzer(openRouterClient)
    val queryOptimizer = QueryOptimizer(openRouterClient)
    val aiVerifier = AIVerifier(openRouterClient)
    val instructionGenerator = InstructionGenerator(openRouterClient)
    val orchestrator = LearningPathOrchestrator(
        goalAnalyzer = goalAnalyzer,
        queryOptimizer = queryOptimizer,
        instructionGenerator = instructionGenerator,
        aiVerifier = aiVerifier
    )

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
    
    val aiCourseGenerateService = AiCourseGenerateServiceImpl(
        courseService = courseService,
        orchestrator = orchestrator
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
        ),
        aiCourseGenController = AICourseGenController(
            aiCourseGenService = aiCourseGenerateService
        )
    )

}