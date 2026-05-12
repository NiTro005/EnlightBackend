package domain.repository.course

import domain.model.course.CourseType
import infrastructure.database.CourseTypes

interface CourseTypeRepository {
    suspend fun getAll(): List<CourseType>
    suspend fun getByType(type: String): CourseType?
    suspend fun getById(typeId: Int): CourseType?
    suspend fun insert(name: CourseTypes, description: String? = null, color: String): CourseType
    suspend fun update(typeId: Int, description: String): CourseType
    suspend fun delete(typeId: Int): Boolean
}