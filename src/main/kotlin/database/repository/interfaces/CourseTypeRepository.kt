package database.repository.interfaces

import models.course.CourseType

interface CourseTypeRepository {
    suspend fun getAll(): List<CourseType>
    suspend fun getByName(name: String): CourseType?
    suspend fun insert(typeName: String, description: String?): CourseType
    suspend fun update(typeId: String, description: String): Boolean
    suspend fun delete(typeId: String): Boolean
}