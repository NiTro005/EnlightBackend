package application.services.user

import application.dto.request.UpdateCourseStatusRequest
import domain.model.user.UserCourse
import domain.model.user.UserModule
import domain.repository.user.UserCourseRepository
import domain.service.UserCourseService

class UserCourseServiceImpl(
    private val userCourseRepository: UserCourseRepository
): UserCourseService {
    override suspend fun getUserCourses(userId: Int): List<UserCourse> {
        TODO("Not yet implemented")
    }

    override suspend fun getAllUserCourseModules(courseId: Int, userId: Int): List<UserModule> {
        TODO("Not yet implemented")
    }

    override suspend fun updateUserCourse(updateRequest: UpdateCourseStatusRequest) {
        TODO("Not yet implemented")
    }
}