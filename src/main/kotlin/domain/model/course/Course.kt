package domain.model.course

import infrastructure.database.CourseTypesEntity
import infrastructure.database.DifficultyType

data class Course(
    val id: Int,
    val title: String,
    val description: String,
    val difficulty: DifficultyType,
    val type: CourseType,
    val likeCount: Int,
)