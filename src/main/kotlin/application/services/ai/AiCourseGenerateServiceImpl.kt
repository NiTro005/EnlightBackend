package application.services.ai

import application.LearningPathOrchestrator
import domain.model.course.Course
import domain.service.AiCourseGenerateService
import domain.service.CourseService
import domain.services.LearningPathBuilder

class AiCourseGenerateServiceImpl(
    private val courseService: CourseService,
    private val orchestrator: LearningPathBuilder
): AiCourseGenerateService {
    private val bannedWords: Set<String> = javaClass.classLoader.getResourceAsStream("banned-words.txt")
        ?.bufferedReader()
        ?.readLines()
        ?.map { it.trim().lowercase() }
        ?.filter { it.isNotEmpty() && !it.startsWith("#") }
        ?.toSet() ?: emptySet()

    override suspend fun generateCourse(userGoal: String): Course {
        require(userGoal.isNotEmpty()) { "User goal cannot be empty" }
        bannedWords.forEach { word ->
            if(userGoal.contains(word, true))
                throw BannedWordException("User goal contains banned word $word")
        }
        val course = orchestrator.build(userGoal)
        return courseService.createCourse(course)
    }
}

class BannedWordException(message: String) : Exception(message)