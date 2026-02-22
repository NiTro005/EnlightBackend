package database.repository.interfaces

import database.StreakEntity
import models.user.UserStreak

interface StreakRepository {
    suspend fun streakIncrement(id: Int): StreakEntity?
    suspend fun streakReset(id: Int): StreakEntity?
}