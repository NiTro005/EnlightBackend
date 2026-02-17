package database.repository.interfaces

import models.course.Course

interface ModuleRepository {
    suspend fun createModule(courseId: Int, title: String, description: String, serialNumber: Int)
}