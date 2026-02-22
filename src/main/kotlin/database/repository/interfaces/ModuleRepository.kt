package database.repository.interfaces

import models.course.Course
import models.course.Module

interface ModuleRepository {
    suspend fun createModule(courseId: Int, title: String, description: String, serialNumber: Int): Module
    suspend fun getByCourseId(courseId: Int): Course?
    suspend fun updateModule(courseId: Int, moduleId: Int, title: String, description: String)
}