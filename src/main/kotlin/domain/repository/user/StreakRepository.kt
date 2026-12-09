package domain.repository.user

import infrastructure.database.StreakEntity

interface StreakRepository {
    suspend fun streakIncrement(id: Int): StreakEntity?
    suspend fun streakReset(id: Int): StreakEntity?
}