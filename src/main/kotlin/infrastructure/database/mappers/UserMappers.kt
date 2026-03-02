package infrastructure.database.mappers

import domain.model.course.Course
import infrastructure.database.StreakEntity
import infrastructure.database.UserEntity
import domain.model.user.User
import domain.model.user.UserCourse
import domain.model.user.UserModule
import domain.model.user.UserStreak
import infrastructure.database.ModuleProgressEntity
import infrastructure.database.UserCourseEntity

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

fun UserCourseEntity.toCourse() = UserCourse(
    course = course.toCourse(),
    status = status
)

fun ModuleProgressEntity.toModule() = UserModule(
    module = module.toModule(),
    status = status
)
