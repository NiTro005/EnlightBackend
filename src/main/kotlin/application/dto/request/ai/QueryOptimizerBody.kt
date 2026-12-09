package application.dto.request.ai

import kotlinx.serialization.Serializable

@Serializable
data class QueryOptimizerBody(
    val goal_type: String,
    val topic: String,
    val description: String,
    val category: String,
    val difficulty: String,
    val subtopics: List<Subtopic>
)

@Serializable
data class Subtopic(
    val title: String,
    val description: String
)