package application.dto.response.ai

import kotlinx.serialization.Serializable

@Serializable
data class GoalAnalyzeResponse(
    val goal_type: String,
    val topic: String,
    val description: String,
    val category: String,
    val difficulty: String,
    val subtopics: List<String>
)