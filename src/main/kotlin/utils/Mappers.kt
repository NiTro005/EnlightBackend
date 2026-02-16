package utils

import database.StreakEntity
import database.UserEntity
import models.user.User
import models.user.UserStreak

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
