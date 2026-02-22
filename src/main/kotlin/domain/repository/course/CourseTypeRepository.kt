package domain.repository.course

import domain.model.course.CourseType

interface CourseTypeRepository {
    suspend fun getAll(): List<CourseType>
    suspend fun getByName(name: String): CourseType?
    suspend fun insert(typeName: String, description: String?): CourseType
    suspend fun update(typeId: Int, description: String): Boolean
    suspend fun delete(typeId: Int): Boolean
}