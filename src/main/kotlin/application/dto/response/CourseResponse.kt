package application.dto.response

import kotlinx.serialization.Serializable

@Serializable
data class CourseResponse(
    val id: Int,
    val title: String,
    val description: String,
    val difficulty: String,
    val type: CourseTypeResponse
)

@Serializable
data class CourseTypeResponse(
    val id: Int,
    val name: String,
    val description: String?,
    val color: String
)
