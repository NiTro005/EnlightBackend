package dto
import kotlinx.serialization.Serializable

@Serializable
data class GoalAnalyzeRequest(
    val userId: Long,
    val goalText: String
)