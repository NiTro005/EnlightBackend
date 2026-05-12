package domain.repository.course

import infrastructure.database.DifficultyType
import domain.model.course.Course

interface CourseRepository {
    suspend fun create(title: String, description: String, difficulty: DifficultyType, typeId: Int): Course
    suspend fun likeIncrement(courseId: Int): Int
    suspend fun getCourse(courseId: Int): Course?
    suspend fun getAll(limit: Int = 20): List<Course>
    suspend fun getByFavoritesTypes(favTypes: List<Int>): List<Course>
    suspend fun getByType(courseType: Int): List<Course>
    suspend fun getByFilters(
        query: String?,
        typeId: Int?,
        difficulty: DifficultyType?,
        limit: Int = 20): List<Course>
    suspend fun deleteOldCourses()
    suspend fun delete(courseId: Int): Boolean
}