package domain.repository.user

import infrastructure.database.CourseStatus
import domain.model.course.Course

interface UserCourseRepository {
    suspend fun enroll(userId: Int, courseId: Int, status: CourseStatus = CourseStatus.NOT_STARTED)
    suspend fun unenroll(userId: Int, courseId: Int): Boolean
    suspend fun getUserCourses(userId: Int): List<Course>
    suspend fun updateStatus(userId: Int, courseId: Int, status: CourseStatus = CourseStatus.NOT_STARTED): Boolean
}
