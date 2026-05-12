package infrastructure.repository.course

import domain.model.course.Course
import domain.repository.course.CourseRepository
import infrastructure.database.CourseEntity
import infrastructure.database.CourseTable
import infrastructure.database.CourseTypesEntity
import infrastructure.database.DifficultyType
import infrastructure.database.UserCourseEntity
import infrastructure.database.UserCourseTable
import infrastructure.database.mappers.toCourse
import infrastructure.repository.RepositoryOperations
import org.jetbrains.exposed.sql.Op
import org.jetbrains.exposed.sql.Query
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.wrapAsExpression

class CourseRepositoryImpl: RepositoryOperations(), CourseRepository {
    override suspend fun create(
        title: String,
        description: String,
        difficulty: DifficultyType,
        typeId: Int): Course = safeQuery("create course $title") {
        CourseEntity.new {
            this.title = title
            this.description = description
            this.difficulty = difficulty
            this.type = CourseTypesEntity[typeId]
        }.toCourse()
    }

    override suspend fun delete(courseId: Int): Boolean =
        safeQuery("delete course: $courseId") {
            val countUses = UserCourseTable.select(UserCourseTable.courseId eq courseId).count()
            if (countUses > 0) {
                return@safeQuery false
            }
        CourseEntity.findById(courseId)?.let {
            it.delete()
            true
        } ?: false
    }

    override suspend fun deleteOldCourses() =
        safeQuery("delete course old") {
        val emptyCourses = CourseEntity.find {
            CourseTable.id notInSubQuery(
                    UserCourseTable.select(UserCourseTable.courseId).withDistinct()
            )
        }.forEach { it.delete() }
    }

    override suspend fun getAll(limit: Int): List<Course> =
        safeQuery("get all courses") {
        val courses = CourseEntity.all()
            .orderBy(CourseTable.likeCount to SortOrder.DESC)
            .limit(limit)
        courses.map {
            it.toCourse()
        }
    }

    override suspend fun getByFavoritesTypes(favTypes: List<Int>): List<Course> =
        safeQuery("get course recommendations") {
            if (favTypes.isEmpty()) {
                return@safeQuery CourseEntity.all()
                    .orderBy(CourseTable.likeCount to SortOrder.DESC)
                    .limit(20)
                    .map { it.toCourse() }
            }

            val typesToProcess = favTypes.take(2)
            val allCourses = mutableListOf<Course>()

            for (typeId in typesToProcess) {
                val coursesOfType = CourseEntity.find { CourseTable.typeId eq typeId }

                allCourses.addAll(
                    coursesOfType
                        .orderBy(CourseTable.likeCount to SortOrder.DESC)
                        .limit(5)
                        .map { it.toCourse() }
                )

                allCourses.addAll(
                    coursesOfType
                        .orderBy(CourseTable.createdAt to SortOrder.DESC)
                        .limit(5)
                        .map { it.toCourse() }
                )
            }

            return@safeQuery allCourses
                .distinctBy { it.id }
                .take(20)
        }

    override suspend fun getByType(courseType: Int): List<Course> =
        safeQuery("get courses by type $courseType") {
        CourseEntity
            .find { CourseTable.typeId eq courseType }
            .map { it.toCourse() }
    }

    override suspend fun getCourse(courseId: Int): Course? =
        safeQuery("get course by id $courseId") {
        CourseEntity.findById(courseId)?.toCourse()
    }

    override suspend fun getByFilters(
        query: String?,
        typeId: Int?,
        difficulty: DifficultyType?,
        limit: Int
    ): List<Course> = safeQuery("get courses by filters") {
        val courses = CourseEntity.find {
            val conditions = mutableListOf<Op<Boolean>>()
            query?.let { conditions.add(CourseTable.title like "%$query%") }
            typeId?.let { conditions.add(CourseTable.typeId eq it) }
            difficulty?.let { conditions.add(CourseTable.difficulty eq it) }

            if (conditions.isEmpty()) Op.TRUE
            else conditions.reduce { acc, op -> acc and op }
        }
            .orderBy(CourseTable.likeCount to SortOrder.DESC)
            .limit(limit)

        courses.map { it.toCourse() }
        }


    override suspend fun likeIncrement(courseId: Int): Int =
        safeQuery("like increment $courseId") {
        CourseEntity.findById(courseId)?.let {
            it.likeCount++
            val count = it.likeCount
            count
        } ?: 0
    }
}