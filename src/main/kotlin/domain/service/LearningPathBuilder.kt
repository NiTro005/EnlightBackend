package domain.services

import dto.InstructionGeneratorResponse

interface LearningPathBuilder {

    suspend fun build(userGoal: String): InstructionGeneratorResponse

}