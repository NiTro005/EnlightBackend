package domain.model.user

import domain.model.course.Module
import infrastructure.database.ModuleProgressStatus

data class UserModule(
    val module: Module,
    val status: ModuleProgressStatus
)