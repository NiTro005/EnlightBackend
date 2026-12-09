package application.dto.response.ai
import kotlinx.serialization.Serializable

@Serializable
data class VerifierResult(
    val status: String,
    val reason: String,
    val required_fixes: List<String>,
    val confidence: Double
)