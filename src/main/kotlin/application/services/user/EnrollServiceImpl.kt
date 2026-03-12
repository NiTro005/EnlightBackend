package application.services.user

import domain.repository.user.UserCourseRepository
import domain.service.EnrollService

class EnrollServiceImpl(
    private val userCourseRepository: UserCourseRepository
): EnrollService {
    override suspend fun enroll(courseId: Int, userId: Int) {
        val success = userCourseRepository.enroll(
            courseId, userId)
        if(!success) { throw IllegalStateException("Failed to enroll course") }

    }

    override suspend fun unenroll(courseId: Int, userId: Int) {
        val success = userCourseRepository.unenroll(
            courseId, userId)
        if(!success) { throw IllegalStateException("Failed to unenroll course") }
    }
}