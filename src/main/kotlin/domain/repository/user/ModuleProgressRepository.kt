package domain.repository.user

import domain.model.user.UserModule
import infrastructure.database.ModuleProgressStatus

interface ModuleProgressRepository {
    suspend fun getStatus(userId: Int, moduleId: Int): ModuleProgressStatus?
    suspend fun getAllModulesByCourse(userId: Int, courseId: Int): List<UserModule>
    suspend fun updateStatus(userId: Int, moduleId: Int, status: ModuleProgressStatus): Boolean
    //suspend fun getModulesCount(userId: Int, courseId: Int): Pair<Int, Int>
    suspend fun getUserCourseProgress(userId: Int): Map<Int, Int>
}