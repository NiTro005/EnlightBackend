package domain.repository.user

import infrastructure.database.CourseStatus
import domain.model.course.Course
import domain.model.course.CourseType
import domain.model.user.UserCourse
import infrastructure.database.CourseTypes

interface UserCourseRepository {
    suspend fun enroll(userId: Int, courseId: Int, status: CourseStatus = CourseStatus.NOT_STARTED): Boolean
    suspend fun unenroll(userId: Int, courseId: Int): Boolean
    suspend fun getUserCourses(userId: Int): List<UserCourse>
    suspend fun getMostFavoritesCourseTypes(userId: Int): List<CourseTypes>
    suspend fun updateStatus(userId: Int, courseId: Int, status: CourseStatus = CourseStatus.NOT_STARTED): Boolean
}
