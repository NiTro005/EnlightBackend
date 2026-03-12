package domain.model.user

import domain.model.course.Course
import infrastructure.database.CourseStatus

data class UserCourse(
    val course: Course,
    val status: CourseStatus
)
