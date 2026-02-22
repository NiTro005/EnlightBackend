package domain.repository.user

import infrastructure.database.ModuleProgressStatus

interface ModuleProgressRepository {
    suspend fun start(userId: Int, moduleId: Int): Boolean
    suspend fun getStatus(userId: Int, moduleId: Int): ModuleProgressStatus?
    suspend fun getByCourse(userId: Int, courseId: Int): Map<Int, ModuleProgressStatus>
    suspend fun updateStatus(userId: Int, moduleId: Int, status: ModuleProgressStatus): Boolean
    suspend fun complete(userId: Int, moduleId: Int): Boolean
}