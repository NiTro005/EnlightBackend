package models.course

import database.DifficultyType
import models.course.Module

data class Course(
    val id: Int,
    val title: String,
    val description: String,
    val difficulty: DifficultyType,
    val type: CourseType,
    val likeCount: Int,
    val modules: List<Module> = listOf(),
)