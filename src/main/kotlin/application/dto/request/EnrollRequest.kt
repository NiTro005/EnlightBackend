package application.dto.request

import kotlinx.serialization.Serializable

@Serializable
data class EnrollRequest(
    val userId: Int,
    val courseId: Int
)