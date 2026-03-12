package infrastructure.repository.user

import domain.model.course.Module
import domain.model.user.UserModule
import domain.repository.user.ModuleProgressRepository
import infrastructure.database.ModuleProgressEntity
import infrastructure.database.ModuleProgressStatus
import infrastructure.database.ModuleProgressTable
import infrastructure.database.ModuleTable
import infrastructure.repository.RepositoryOperations
import org.jetbrains.exposed.sql.Case
import org.jetbrains.exposed.sql.ExpressionAlias
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.SqlExpressionBuilder.div
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.alias
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.count
import org.jetbrains.exposed.sql.countDistinct
import org.jetbrains.exposed.sql.intLiteral
import org.jetbrains.exposed.sql.or
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.sum

class ModuleProgressRepositoryImpl: RepositoryOperations(), ModuleProgressRepository {
    override suspend fun getAllModulesByCourse(userId: Int, courseId: Int): List<UserModule> =
        safeQuery("get all user $userId modules by courseId $courseId ") {
            (ModuleTable innerJoin ModuleProgressTable)
                .selectAll()
                .where {
                    (ModuleTable.courseId eq courseId) and
                            (ModuleProgressTable.userId eq userId)
                }
                .orderBy(ModuleTable.serialNumber to SortOrder.ASC)
                .map { row ->
                    UserModule(
                        module = Module(
                            id = row[ModuleTable.id].value,
                            title = row[ModuleTable.title],
                            description = row[ModuleTable.description],
                            serialNumber = row[ModuleTable.serialNumber],
                            workHours = row[ModuleTable.workHours]
                        ),
                        status = row[ModuleProgressTable.status]
                    )
                }

    }

    override suspend fun getStatus(userId: Int, moduleId: Int): ModuleProgressStatus? =
        safeQuery("get $moduleId status by user $userId") {
            this.findEntity(userId, moduleId)?.status
    }

    override suspend fun updateStatus(userId: Int, moduleId: Int, status: ModuleProgressStatus): Boolean =
        safeQuery("update user status set $status :$userId and module $moduleId") {
            this.findEntity(userId, moduleId)?.let {
                    it.status = status
                    true
                } ?: false
    }

    /*override suspend fun getModulesCount(userId: Int, courseId: Int): Pair<Int, Int> =
        safeQuery("get modules count for user $userId and course $courseId") {
            val total = ModuleTable
                .select(ModuleTable.id.count())
                .where { ModuleTable.courseId eq courseId }
                .first()[ModuleTable.id.count()]

            val completed = (ModuleTable innerJoin ModuleProgressTable)
                .select(ModuleProgressTable.id.count())
                .where {
                    (ModuleTable.courseId eq courseId) and
                            (ModuleProgressTable.userId eq userId) and
                            (ModuleProgressTable.status eq ModuleProgressStatus.COMPLETED)
                }
                .first()[ModuleProgressTable.id.count()]

            Pair(total.toInt(), completed.toInt())
        }*/

    override suspend fun getUserCourseProgress(userId: Int): Map<Int, Int> =
        safeQuery("get user $userId courses progress") {

            val totalModules = ModuleTable.id.count()

            val completedModules = Case()
                .When(ModuleProgressTable.status eq ModuleProgressStatus.COMPLETED, intLiteral(1))
                .Else(intLiteral(0))
                .sum()

            (ModuleTable innerJoin ModuleProgressTable)
                .select(ModuleTable.courseId, totalModules, completedModules)
                .where {
                    ModuleProgressTable.userId eq userId
                }
                .groupBy(ModuleTable.courseId)
                .associate { row ->

                    val courseId = row[ModuleTable.courseId].value
                    val total = row[totalModules].toInt()
                    val completed = row[completedModules]?.toInt() ?: 0

                    courseId to if (total == 0) 0 else completed * 100 / total
                }
        }

    private suspend fun findEntity(userId: Int, moduleId: Int): ModuleProgressEntity? {
        return ModuleProgressEntity.find {
            (ModuleProgressTable.userId eq userId) and
                    (ModuleProgressTable.moduleId eq moduleId)
        }.firstOrNull()
    }
}