package application.services.user

import application.dto.request.UpdateCourseStatusRequest
import domain.model.course.Course
import domain.model.user.UserCourse
import domain.model.user.UserCourseWithProgress
import domain.model.user.UserModule
import domain.repository.course.CourseRepository
import domain.repository.user.ModuleProgressRepository
import domain.repository.user.UserCourseRepository
import domain.service.UserCourseService
import infrastructure.database.CourseStatus
import infrastructure.database.CourseTypes

class UserCourseServiceImpl(
    private val userCourseRepository: UserCourseRepository,
    private val moduleProgressRepository: ModuleProgressRepository,
    private val courseRepository: CourseRepository,
): UserCourseService {
    override suspend fun getUserCourses(userId: Int): List<UserCourseWithProgress> {
        val courses = userCourseRepository.getUserCourses(userId)
        val coursesProgress = moduleProgressRepository.getUserCourseProgress(userId)
        return courses.map {
            UserCourseWithProgress(
                course = it,
                progress = coursesProgress[it.course.id] ?: 0
            )
        }
    }

    override suspend fun getAllUserCourseModules(courseId: Int, userId: Int): List<UserModule> {
        return moduleProgressRepository.getAllModulesByCourse(userId, courseId)
    }

    override suspend fun getRecommendations(userId: Int): List<Course> {
        val favTypes = userCourseRepository.getMostFavoritesCourseTypes(userId)
        return courseRepository.getByFavoritesTypes(favTypes)
    }

    override suspend fun updateUserCourse(updateRequest: UpdateCourseStatusRequest) {
        val status = try {
            CourseStatus.valueOf(updateRequest.status.uppercase())
        } catch (e: IllegalArgumentException) {
            throw IllegalArgumentException(
                "Unknown course status: ${updateRequest.status}"
            )
        }
        val success = userCourseRepository.updateStatus(updateRequest.userId, updateRequest.courseId, status)
        if (!success) { throw IllegalStateException("Failed to update user course") }
    }

}