package domain.service

import application.dto.request.CourseTypeRequest
import application.dto.response.ai.InstructionGeneratorResponse
import domain.model.course.Course
import domain.model.course.CourseType
import domain.model.course.Module

interface CourseService {
    suspend fun addCourseType(courseType: CourseTypeRequest): CourseType
    suspend fun createCourse(course: InstructionGeneratorResponse): Course
    suspend fun deleteCourse(courseId: Int)
    suspend fun getCourse(courseId: Int): Course
    suspend fun getAllCourses(limit: Int = 20): List<Course>
    suspend fun getAllCourseModules(courseId: Int): List<Module>
    suspend fun likeCourse(courseId: Int)
}