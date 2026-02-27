package infrastructure.repository.user

import domain.repository.user.StreakRepository
import infrastructure.database.DatabaseFactory
import infrastructure.database.StreakEntity
import infrastructure.repository.RepositoryOperations
import java.time.LocalDateTime

class StreakRepositoryImpl: RepositoryOperations(), StreakRepository {
    override suspend fun streakIncrement(id: Int) =
        safeQuery("streak.increment $id") {
        StreakEntity.Companion.findByIdAndUpdate(id) {
            it.currentStreak += 1
            it.lastActivity = LocalDateTime.now()
        }
    }

    override suspend fun streakReset(id: Int) =
        safeQuery("streak.increment reset $id") {
        StreakEntity.Companion.findByIdAndUpdate(id) {
            if (it.maxStreak < it.currentStreak) it.maxStreak = it.currentStreak
            it.currentStreak = 0
        }
    }
}