package database.repository.interfaces

import database.CourseEntity
import database.DifficultyType
import models.course.Course

interface CourseRepository {
    suspend fun create(title: String, description: String, difficulty: DifficultyType, type: String)
    suspend fun likeIncrement()
    suspend fun getCourse(courseId: Int): Course?
    suspend fun deleteOldCourses()
}