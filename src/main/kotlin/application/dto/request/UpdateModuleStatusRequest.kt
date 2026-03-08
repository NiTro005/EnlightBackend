package application.dto.request

import infrastructure.database.ModuleProgressStatus
import kotlinx.serialization.Serializable

@Serializable
data class UpdateModuleStatusRequest(
    val userId: Int,
    val moduleId: Int,
    val status: String
)