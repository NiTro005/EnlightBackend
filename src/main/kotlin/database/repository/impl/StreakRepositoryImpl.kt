package database.repository.impl

import database.DatabaseFactory.dbQuery
import database.StreakEntity
import database.repository.interfaces.StreakRepository
import org.jetbrains.exposed.sql.javatime.CurrentDateTime
import java.time.LocalDateTime

class StreakRepositoryImpl: StreakRepository {
    override suspend fun streakIncrement(id: Int) = dbQuery {
        StreakEntity.findByIdAndUpdate(id) {
            it.currentStreak += 1
            it.lastActivity = LocalDateTime.now()
        }
    }

    override suspend fun streakReset(id: Int) = dbQuery {
        StreakEntity.findByIdAndUpdate(id) {
            if(it.maxStreak < it.currentStreak) it.maxStreak = it.currentStreak
            it.currentStreak = 0
        }
    }
}