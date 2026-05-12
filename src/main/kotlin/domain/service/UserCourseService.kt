package domain.service

import application.dto.request.UpdateCourseStatusRequest
import domain.model.course.Course
import domain.model.user.UserCourse
import domain.model.user.UserCourseWithProgress
import domain.model.user.UserModule

interface UserCourseService {
    suspend fun getUserCourses(userId: Int): List<UserCourseWithProgress>
    suspend fun updateUserCourse(updateRequest: UpdateCourseStatusRequest)
    suspend fun getAllUserCourseModules(courseId: Int, userId: Int): List<UserModule>
    suspend fun getRecommendations(userId: Int): List<Course>
}