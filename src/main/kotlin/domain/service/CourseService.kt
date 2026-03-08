package domain.service

import application.dto.request.CourseCreateRequest
import domain.model.course.Course
import domain.model.course.CourseType

interface CourseService {
    suspend fun addCourseType(name: String, color: String, description: String? = null): CourseType
    suspend fun createCourse(course: CourseCreateRequest): Course
    suspend fun deleteCourse(courseId: Int): Boolean
    suspend fun getCourse(courseId: Int): Course
    suspend fun getAllCourses(limit: Int = 20): List<Course>
    suspend fun getAllCourseModules(courseId: Int): List<Module>
}