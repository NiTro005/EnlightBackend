package dto

import kotlinx.serialization.Serializable

@Serializable
data class LearningStep(
    val title: String,
    val explanation: String,
    val checklist: List<String>,
    val exercises: List<String>
)

@Serializable
data class InstructionGeneratorResponse(
    val topic: String,
    val steps: List<LearningStep>
)
