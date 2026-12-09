package application.services.user

import application.dto.request.UpdateModuleStatusRequest
import domain.repository.user.ModuleProgressRepository
import domain.service.ModuleProgressService
import infrastructure.database.ModuleProgressStatus

class ModuleProgressServiceImpl(
    private val moduleProgressRepository: ModuleProgressRepository
): ModuleProgressService {
    override suspend fun updateStatus(request: UpdateModuleStatusRequest) {
        val status = try {
            ModuleProgressStatus.valueOf(request.status.uppercase())
        } catch (e: IllegalArgumentException) {
            throw IllegalArgumentException(
                "Unknown module status: ${request.status}"
            )
        }
        val success = moduleProgressRepository.updateStatus(request.userId, request.moduleId, status)
        if (!success) {
            throw IllegalStateException("Failed to update module status: ${request.status}")
        }
    }
}