package models.course

import database.PracticeType

data class Practice(
    val id: Int,
    val type: PracticeType,
    val serialNumber: Int
)