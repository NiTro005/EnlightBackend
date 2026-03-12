package application.dto.request

import infrastructure.database.DifficultyType
import kotlinx.serialization.Serializable

@Serializable
data class CourseCreateRequest(
    val title: String,
    val description: String,
    val difficulty: String,
    val typeId: Int
)
