package application.dto.request

import kotlinx.serialization.Serializable

@Serializable
data class CourseTypeRequest(
    val name: String,
    val description: String? = null,
    val color: String
)
