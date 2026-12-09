package domain.model.course

import infrastructure.database.CourseTypes


data class CourseType(
    val id: Int,
    val name: String,
    val description: String?,
    val color: String,
)