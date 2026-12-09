package domain.repository.course

import infrastructure.database.PracticeType
import domain.model.course.Practice

interface PracticeRepository {
    suspend fun createPractice(moduleId: Int, type: PracticeType, serialNumber: Int): Practice
    suspend fun getByModuleId(moduleId: Int): List<Practice>
}