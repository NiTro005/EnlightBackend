package application.dto.response

import kotlinx.serialization.Serializable

@Serializable
data class UserCourseResponse(
    val status: String,
    val course: CourseResponse
)

@Serializable
data class UserCourseWithProgressResponse(
    val userCourse: UserCourseResponse,
    val progress: Int
)


@Serializable
data class UserCourseModuleResponse(
    val status: String,
    val module: ModuleResponse,
)
