package infrastructure.repository.course

import domain.model.course.Practice
import domain.repository.course.PracticeRepository
import infrastructure.database.PracticeType
import infrastructure.repository.RepositoryOperations

class PracticeRepositoryImpl: RepositoryOperations(), PracticeRepository {
    override suspend fun createPractice(moduleId: Int, type: PracticeType, serialNumber: Int): Practice {
        TODO("Not yet implemented")
    }

    override suspend fun getByModuleId(moduleId: Int): List<Practice> {
        TODO("Not yet implemented")
    }
}