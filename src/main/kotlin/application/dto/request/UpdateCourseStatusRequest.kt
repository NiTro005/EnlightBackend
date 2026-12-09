package application.dto.request

import kotlinx.serialization.Serializable

@Serializable
data class UpdateCourseStatusRequest(
    val userId: Int,
    val courseId: Int,
    val status: String
)
