package infrastructure.database.mappers

import infrastructure.database.StreakEntity
import infrastructure.database.UserEntity
import domain.model.user.User
import domain.model.user.UserStreak

fun UserEntity.toUser() = User(
        id = id.value,
        name = name,
        email = email,
)

fun StreakEntity.toUserStreak() = UserStreak(
    maxStreak = maxStreak,
    currentStreak = currentStreak,
    lastActivity = lastActivity.toString()
)
