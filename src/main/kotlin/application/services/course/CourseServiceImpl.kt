package application.services.course

import application.dto.request.CourseTypeRequest
import application.dto.request.CoursesFiltersRequest
import application.dto.response.ai.InstructionGeneratorResponse
import application.mappers.toModuleTheory
import domain.model.course.Course
import domain.model.course.CourseType
import domain.model.course.Module
import domain.repository.course.CourseRepository
import domain.repository.course.CourseTypeRepository
import domain.repository.course.ModuleRepository
import domain.repository.user.UserCourseRepository
import domain.service.CourseService
import infrastructure.database.CourseTypes
import infrastructure.database.DifficultyType

class CourseServiceImpl(
    private val courseRepository: CourseRepository,
    private val courseTypeRepository: CourseTypeRepository,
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
        require(course.title.isNotBlank()) { "Course title must not be blank" }
        require(course.description.isNotBlank()) { "Course description must not be blank" }

        val difficulty = runCatching {
            DifficultyType.valueOf(course.difficulty.trim().uppercase())
        }.getOrElse {
            throw IllegalArgumentException(
                "Unknown difficulty: '${course.difficulty}'. " +
                        "Allowed values: ${DifficultyType.values().joinToString { it.name.lowercase() }}"
            )
        }

        val typeName = runCatching {
            CourseTypes.valueOf(course.type.trim().uppercase())
        }.getOrElse {
            throw IllegalArgumentException(
                "Unknown course type: '${course.type}'. " +
                        "Allowed values: ${CourseTypes.values().joinToString { it.name.lowercase() }}"
            )
        }

        val courseType = courseTypeRepository.getByType(typeName.name)
            ?: throw IllegalArgumentException("Course type '${typeName.name.lowercase()}' not found")

        val createdCourse = courseRepository.create(
            title = course.title,
            description = course.description,
            difficulty = difficulty,
            typeId = courseType.id
        )

        course.modules.forEach { module ->
            moduleRepository.createModule(
                courseId = createdCourse.id,
                title = module.title,
                description = module.description,
                serialNumber = module.serialNumber,
                workHours = module.workHours,
                theory = module.theory.toModuleTheory()
            )
        }

        return createdCourse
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

    override suspend fun getByFilters(
        query: String?,
        typeId: Int?,
        difficulty: String?,
        limit: Int
    ): List<Course> {
        query?.let { query ->
            require(query.isNotBlank()) { "Query must not be blank" }
        }

        val difficultyType = difficulty?.let { diff ->
            val trimmed = diff.trim().uppercase()
            try {
                DifficultyType.valueOf(trimmed)
            } catch (e: IllegalArgumentException) {
                throw IllegalArgumentException("Unknown difficulty: '$diff'")
            }
        }

        return courseRepository.getByFilters(
            query = query,
            typeId = typeId,
            difficulty = difficultyType,
            limit = limit
        )
    }

    override suspend fun getAllCourseModules(courseId: Int): List<Module> {
        this.getCourse(courseId)
        return moduleRepository.getByCourseId(courseId)
    }

    override suspend fun likeCourse(courseId: Int) {
        courseRepository.likeIncrement(courseId)
    }
}