package application.dto.response.ai

import kotlinx.serialization.Serializable

@Serializable
data class PracticeDto(
    val type: String,
    val serialNumber: Int
)

@Serializable
data class ModuleDto(
    val title: String,
    val description: String,
    val serialNumber: Int,
    val workHours: Int,
    val practices: List<PracticeDto>
)

@Serializable
data class InstructionGeneratorResponse(
    val title: String,
    val description: String,
    val modules: List<ModuleDto>
)