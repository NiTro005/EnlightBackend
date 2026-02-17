package database.repository.interfaces

import models.course.CourseType

interface CourseTypeRepository {
    suspend fun getAll(): List<CourseType>
    suspend fun insert(typeName: String, description: String?)
}