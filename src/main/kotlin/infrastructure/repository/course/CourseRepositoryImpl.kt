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
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq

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

    override suspend fun likeIncrement(courseId: Int): Int =
        safeQuery("like increment $courseId") {
        CourseEntity.findById(courseId)?.let {
            it.likeCount++
            val count = it.likeCount
            count
        } ?: 0
    }
}