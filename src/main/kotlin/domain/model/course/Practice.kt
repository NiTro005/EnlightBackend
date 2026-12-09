package domain.model.course

import infrastructure.database.PracticeType

data class Practice(
    val id: Int,
    val type: PracticeType,
    val serialNumber: Int
)