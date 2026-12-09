package infrastructure.repository.course

import domain.model.ai.ModuleTheory
import domain.model.course.Course
import domain.model.course.Module
import domain.repository.course.ModuleRepository
import infrastructure.database.CourseEntity
import infrastructure.database.ModuleEntity
import infrastructure.database.ModuleTable
import infrastructure.database.mappers.toModule
import infrastructure.repository.RepositoryOperations
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq

class ModuleRepositoryImpl: RepositoryOperations(), ModuleRepository {
    override suspend fun createModule(
        courseId: Int,
        title: String,
        description: String,
        serialNumber: Int,
        workHours: Int,
        theory: ModuleTheory): Module =
        safeQuery("create module for $courseId: $title serial number $serialNumber"){
        ModuleEntity.new {
            this.title = title
            this.description = description
            this.serialNumber = serialNumber
            this.workHours = workHours
            this.theory = theory
            this.course = CourseEntity[courseId]
        }.toModule()
    }

    override suspend fun getByCourseId(courseId: Int): List<Module> =
        safeQuery("get module by courseId: $courseId") {
            ModuleEntity.find { ModuleTable.courseId eq courseId }
                .orderBy(ModuleTable.serialNumber to SortOrder.ASC)
                .map { it.toModule() }
        }


    /*override suspend fun updateModule(courseId: Int, moduleId: Int, title: String, description: String) {
        TODO("Not yet implemented")
    }*/
}