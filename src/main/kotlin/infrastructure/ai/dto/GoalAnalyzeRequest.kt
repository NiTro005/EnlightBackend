package infrastructure.ai.dto

data class GoalAnalyzeRequest(
    val userId: Long,
    val goalText: String
)