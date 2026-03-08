package domain.service

import application.dto.request.UpdateCourseStatusRequest
import application.dto.request.UserCourseDataRequest
import domain.model.user.UserCourse
import domain.model.user.UserModule

interface UserCourseService {
    suspend fun getUserCourses(userId: Int): List<UserCourse>
    suspend fun updateUserCourse(updateRequest: UpdateCourseStatusRequest): Boolean
    suspend fun getCourseProgress(courseRequest: UserCourseDataRequest): Int
    suspend fun getAllUserCourseModules(courseRequest: UserCourseDataRequest): List<UserModule>
}