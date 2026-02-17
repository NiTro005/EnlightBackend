package database.repository.interfaces

import database.PracticeType

interface PracticeRepository {
    suspend fun createPractice(moduleId: Int, type: PracticeType)
}