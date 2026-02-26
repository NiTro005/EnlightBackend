package infrastructure.repository.course

import domain.model.course.Course
import domain.repository.course.CourseRepository
import infrastructure.database.CourseEntity
import infrastructure.database.CourseTable.typeId
import infrastructure.database.CourseTypesEntity
import infrastructure.database.CourseTypesTable
import infrastructure.database.DifficultyType

class CourseRepositoryImpl: CourseRepository {
    override suspend fun create(title: String, description: String, difficulty: DifficultyType, type: String): Course {
        TODO()
    }

    override suspend fun delete(courseId: Int): Boolean {
        TODO("Not yet implemented")
    }

    override suspend fun deleteOldCourses() {
        TODO("Not yet implemented")
    }

    override suspend fun getAll(): List<Course> {
        TODO("Not yet implemented")
    }

    override suspend fun getByType(courseType: Int): List<Course> {
        TODO("Not yet implemented")
    }

    override suspend fun getCourse(courseId: Int): Course? {
        TODO("Not yet implemented")
    }

    override suspend fun likeIncrement(courseId: Int): Int {
        TODO("Not yet implemented")
    }
}