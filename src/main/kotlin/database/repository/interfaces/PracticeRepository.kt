package database.repository.interfaces

import database.PracticeType
import models.course.Practice

interface PracticeRepository {
    suspend fun createPractice(moduleId: Int, type: PracticeType, serialNumber: Int): Practice
    suspend fun getByModuleId(moduleId: Int): List<Practice>
}