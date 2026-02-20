package models.course

import models.course.Practice

data class Module(
    val id: Int,
    val title: String,
    val description: String,
    val serialNumber: Int,
    val workHours: Int,
    val practices: List<Practice> = listOf(),
)