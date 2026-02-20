package database.repository.interfaces

import database.CourseStatus
import models.course.Course
import models.course.CourseType

interface UserCourseRepository {
    suspend fun enroll(userId: Int, courseId: Int, status: CourseStatus = CourseStatus.NOT_STARTED)
    suspend fun unenroll(userId: Int, courseId: Int): Boolean
    suspend fun getUserCourses(userId: Int): List<Course>
    suspend fun updateStatus(userId: Int, courseId: Int, status: CourseStatus = CourseStatus.NOT_STARTED): CourseType
}