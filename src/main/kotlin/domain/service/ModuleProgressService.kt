package domain.service

import application.dto.request.UpdateModuleStatusRequest
import domain.model.user.UserModule

interface ModuleProgressService {
    suspend fun updateStatus(request: UpdateModuleStatusRequest): Boolean
}