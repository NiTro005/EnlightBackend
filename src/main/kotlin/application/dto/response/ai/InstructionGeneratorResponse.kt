package application.dto.response.ai
import kotlinx.serialization.Serializable

@Serializable
data class TheoryDto(
    val blocks: List<TheoryBlockDto>,
    val keyPoints: List<String>
)

@Serializable
data class TheoryBlockDto(
    val type: String,
    val content: String? = null,
    val label: String? = null,
    val items: List<String>? = null,
    val columns: List<String>? = null,
    val rows: List<List<String>>? = null,
    val left: ComparisonSideDto? = null,
    val right: ComparisonSideDto? = null,
)

@Serializable
data class ComparisonSideDto(
    val title: String,
    val items: List<String>
)

@Serializable
data class ModuleDto(
    val title: String,
    val description: String,
    val serialNumber: Int,
    val workHours: Int,
    val theory: TheoryDto
)

@Serializable
data class InstructionGeneratorResponse(
    val title: String,
    val description: String,
    val difficulty: String,
    val type: String,
    val modules: List<ModuleDto>
)