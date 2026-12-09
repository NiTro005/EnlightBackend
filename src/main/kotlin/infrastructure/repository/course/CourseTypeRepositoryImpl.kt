package infrastructure.repository.course

import domain.model.course.CourseType
import domain.repository.course.CourseTypeRepository
import infrastructure.database.CourseTypes
import infrastructure.database.CourseTypesEntity
import infrastructure.database.CourseTypesTable
import infrastructure.database.mappers.toCourseType
import infrastructure.repository.RepositoryOperations

class CourseTypeRepositoryImpl: RepositoryOperations(), CourseTypeRepository {
    override suspend fun insert(name: CourseTypes, description: String?, color: String): CourseType =
    safeQuery("insert course type $name") {
        CourseTypesEntity.new {
            this.name = name
            this.description = description
            this.color = color
        }.toCourseType()
    }

    override suspend fun delete(typeId: Int): Boolean =
        safeQuery("delete course type $typeId") {
            CourseTypesEntity.findById(typeId)?.let {
                it.delete()
                true
            } ?: false
    }

    override suspend fun update(typeId: Int, description: String): CourseType =
        safeQuery("update course type $typeId") {
            val courseType = CourseTypesEntity.findById(typeId) ?: throw NoSuchElementException("Course type with id $typeId not found")
            courseType.description = description
            courseType.toCourseType()
    }

    override suspend fun getAll(): List<CourseType> =
        safeQuery("get all course types") {
            CourseTypesEntity.all().map { it.toCourseType() }
    }

    override suspend fun getByType(type: String): CourseType? =
        safeQuery("get course type by type $type") {
        CourseTypesEntity.find { CourseTypesTable.name eq CourseTypes.valueOf(type) }.firstOrNull()?.toCourseType()
    }

    override suspend fun getById(typeId: Int): CourseType? =
        safeQuery("get course with id '$typeId'") {
            CourseTypesEntity.findById(typeId)?.toCourseType()
        }
}