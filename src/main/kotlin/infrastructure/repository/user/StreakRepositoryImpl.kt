package infrastructure.repository.user

import domain.repository.user.StreakRepository
import infrastructure.database.DatabaseFactory
import infrastructure.database.StreakEntity
import java.time.LocalDateTime

class StreakRepositoryImpl: StreakRepository {
    override suspend fun streakIncrement(id: Int) = DatabaseFactory.dbQuery {
        StreakEntity.Companion.findByIdAndUpdate(id) {
            it.currentStreak += 1
            it.lastActivity = LocalDateTime.now()
        }
    }

    override suspend fun streakReset(id: Int) = DatabaseFactory.dbQuery {
        StreakEntity.Companion.findByIdAndUpdate(id) {
            if (it.maxStreak < it.currentStreak) it.maxStreak = it.currentStreak
            it.currentStreak = 0
        }
    }
}