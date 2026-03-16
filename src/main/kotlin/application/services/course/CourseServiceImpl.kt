package application.services.course

import application.dto.request.CourseTypeRequest
import application.dto.response.ai.InstructionGeneratorResponse
import domain.model.course.Course
import domain.model.course.CourseType
import domain.model.course.Module
import domain.repository.course.CourseRepository
import domain.repository.course.CourseTypeRepository
import domain.repository.course.ModuleRepository
import domain.repository.user.UserCourseRepository
import domain.service.CourseService
import infrastructure.database.CourseTypes

class CourseServiceImpl(
    private val courseRepository: CourseRepository,
    private val courseTypeRepository: CourseTypeRepository,
    private val userCourseRepository: UserCourseRepository,
    private val moduleRepository: ModuleRepository
): CourseService {
    override suspend fun addCourseType(courseType: CourseTypeRequest): CourseType {
        require(courseType.name.isNotBlank()) { "Name must not be blank" }
        require(courseType.color.isNotBlank()) { "Color must not be blank" }
        require(courseType.color.matches(Regex("^#([0-9a-fA-F]{6}|[0-9a-fA-F]{8})$"))) {
            "Color must be in format #RRGGBB or #AARRGGBB. Got: ${courseType.color}"
        }
        val typeName = CourseTypes.values()
            .find { it.name.equals(courseType.name.trim(), ignoreCase = true) }
            ?: throw IllegalArgumentException(
                "Unknown course type: '${courseType.name}'. " +
                        "Allowed values: ${CourseTypes.values().joinToString { it.name.lowercase() }}"
            )

        return courseTypeRepository.insert(
            name = typeName,
            description = courseType.description,
            color = courseType.color
        )
    }

    override suspend fun createCourse(course: InstructionGeneratorResponse): Course {
        TODO("Not yet implemented")
    }

    override suspend fun deleteCourse(courseId: Int) {
        val deleted = courseRepository.delete(courseId)
        if(!deleted) {
            throw IllegalStateException("course by id $courseId could not be deleted")
        }
    }

    override suspend fun getCourse(courseId: Int): Course {
        return courseRepository.getCourse(courseId) ?:
        throw IllegalArgumentException("course with id $courseId could not be found")
    }

    override suspend fun getAllCourses(limit: Int): List<Course> {
        return courseRepository.getAll(limit)
    }

    override suspend fun getAllCourseModules(courseId: Int): List<Module> {
        this.getCourse(courseId)
        return moduleRepository.getByCourseId(courseId)
    }
}