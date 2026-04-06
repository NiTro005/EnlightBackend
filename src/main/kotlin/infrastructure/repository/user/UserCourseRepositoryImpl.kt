package infrastructure.repository.user

import domain.model.course.CourseType
import domain.model.user.UserCourse
import domain.repository.user.UserCourseRepository
import infrastructure.database.CourseEntity
import infrastructure.database.CourseStatus
import infrastructure.database.CourseTable
import infrastructure.database.CourseTypes
import infrastructure.database.CourseTypesEntity
import infrastructure.database.CourseTypesTable
import infrastructure.database.ModuleProgressEntity
import infrastructure.database.ModuleProgressStatus
import infrastructure.database.ModuleProgressTable
import infrastructure.database.UserCourseEntity
import infrastructure.database.UserCourseTable
import infrastructure.database.UserEntity
import infrastructure.database.mappers.toCourse
import infrastructure.database.mappers.toCourseType
import infrastructure.repository.RepositoryOperations
import org.jetbrains.exposed.dao.with
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.count
import org.jetbrains.exposed.sql.wrapAsExpression

class UserCourseRepositoryImpl: RepositoryOperations(), UserCourseRepository {
    override suspend fun enroll(userId: Int, courseId: Int, status: CourseStatus): Boolean =
        safeQuery("enroll user $userId on courseId $courseId;") {
            val alreadyEnrolled = UserCourseEntity.find {
                (UserCourseTable.userId eq userId) and (UserCourseTable.courseId eq courseId)
            }.firstOrNull()

            if (alreadyEnrolled != null) return@safeQuery false

            val course = CourseEntity[courseId]
            val user = UserEntity[userId]
            UserCourseEntity.new {
                this.user = user
                this.course = course
                this.status = status
            }

            val modules = course.modules
                .sortedBy { it.serialNumber }

            modules.forEachIndexed { index, module ->
                ModuleProgressEntity.new {
                    this.module = module
                    this.user = user
                    this.status =
                        if (index == 0)
                            ModuleProgressStatus.AVAILABLE
                        else
                            ModuleProgressStatus.LOCKED
                }
            }
            true
        }

    override suspend fun unenroll(userId: Int, courseId: Int): Boolean =
        safeQuery("unenroll user $userId on courseId $courseId;") {
            val entity = UserCourseEntity.find {
                (UserCourseTable.userId eq userId) and (UserCourseTable.courseId eq courseId)
            }.firstOrNull()
            if (entity != null) {
                ModuleProgressEntity.find { ModuleProgressTable.userId eq userId }
                    .forEach { progress ->
                        if (progress.module.course.id.value == courseId) {
                            progress.delete()
                        }
                    }
                entity.delete()
                true
            } else {
                false
            }
        }

    override suspend fun getUserCourses(userId: Int): List<UserCourse> =
        safeQuery("getUserCourses from user where userId = $userId;") {
        UserCourseEntity.find { UserCourseTable.userId eq userId }
            .with(UserCourseEntity::course)
            .map { it.toCourse() }
    }

    override suspend fun getMostFavoritesCourseTypes(userId: Int): List<CourseTypes> =
        safeQuery("getMostFavoritesCourseTypes from user where userId = $userId") {
            val lastUserCourses = UserCourseEntity.find { UserCourseTable.userId eq userId }
                .orderBy(UserCourseTable.createdAt to SortOrder.DESC)
                .limit(10)
                .map { it.course.id }

            if (lastUserCourses.isEmpty()) return@safeQuery emptyList()

            val typeCounts = CourseTable
                .select(CourseTable.typeId, CourseTable.typeId.count())
                .where { CourseTable.id inList lastUserCourses }
                .groupBy(CourseTable.typeId)
                .orderBy(CourseTable.typeId.count() to SortOrder.DESC)
                .limit(2)
                .map { it[CourseTable.typeId] }

            typeCounts.mapNotNull { typeId ->
                CourseTypesEntity.findById(typeId)?.name
            }
    }

    override suspend fun updateStatus(userId: Int,
                                      courseId: Int, status:
                                      CourseStatus): Boolean =
        safeQuery("updateUserCourse $userId on courseId $courseId status $status") {
            UserCourseEntity.find {
                (UserCourseTable.userId eq userId) and (UserCourseTable.courseId eq courseId)
            }.firstOrNull()
                ?.let { it.status = status
                    true
                } ?: false
    }
}