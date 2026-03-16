package domain.service

import application.dto.request.CourseTypeRequest
import application.dto.response.CourseResponse
import domain.model.course.Course

interface AiCourseGenerateService {
    suspend fun generateCourse(userGoal: String): Course
}