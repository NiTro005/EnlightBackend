package domain.services

import application.dto.response.ai.InstructionGeneratorResponse

interface LearningPathBuilder {

    suspend fun build(userGoal: String): InstructionGeneratorResponse

}