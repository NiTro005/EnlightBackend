package application.dto.request

import kotlinx.serialization.Serializable

@Serializable
data class UserCourseDataRequest(
    val userId: Int,
    val courseId: Int,
)