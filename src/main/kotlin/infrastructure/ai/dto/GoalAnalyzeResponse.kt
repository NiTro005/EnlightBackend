package infrastructure.ai.dto

data class GoalAnalyzeResponse(
    val goal_type: String,
    val topic: String,
    val difficulty: String,
    val subtopics: List<String>
)