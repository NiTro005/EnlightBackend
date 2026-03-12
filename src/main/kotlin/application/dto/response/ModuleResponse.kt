package application.dto.response

import kotlinx.serialization.Serializable

@Serializable
data class ModuleResponse(
    val id: Int,
    val title: String,
    val description: String,
    val serialNumber: Int,
    val workHours: Int
)
