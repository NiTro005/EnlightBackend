package infrastructure.repository.course

import domain.model.course.Course
import domain.model.course.Module
import domain.repository.course.ModuleRepository
import infrastructure.database.CourseEntity
import infrastructure.database.ModuleEntity
import infrastructure.database.mappers.toModule
import infrastructure.repository.RepositoryOperations

class ModuleRepositoryImpl: RepositoryOperations(), ModuleRepository {
    override suspend fun createModule(
        courseId: Int,
        title: String,
        description: String,
        serialNumber: Int,
        workHours: Int): Module =
        safeQuery("create module for $courseId: $title serial number $serialNumber"){
        ModuleEntity.new {
            this.title = title
            this.description = description
            this.serialNumber = serialNumber
            this.workHours = workHours
            this.course = CourseEntity[courseId]
        }.toModule()
    }

    override suspend fun getByCourseId(courseId: Int): List<Module> {
        TODO("Not yet implemented")
    }

    override suspend fun updateModule(courseId: Int, moduleId: Int, title: String, description: String) {
        TODO("Not yet implemented")
    }
}