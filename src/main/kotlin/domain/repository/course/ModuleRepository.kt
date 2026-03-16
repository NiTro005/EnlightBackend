package domain.repository.course

import domain.model.ai.ModuleTheory
import domain.model.course.Course
import domain.model.course.Module

interface ModuleRepository {
    suspend fun createModule(courseId: Int, title: String, description: String, serialNumber: Int, workHours: Int, theory: ModuleTheory): Module
    suspend fun getByCourseId(courseId: Int): List<Module>
    //suspend fun updateModule(courseId: Int, moduleId: Int, title: String, description: String)
}