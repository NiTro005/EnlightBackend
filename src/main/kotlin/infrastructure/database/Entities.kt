package infrastructure.database

import org.jetbrains.exposed.dao.IntEntity
import org.jetbrains.exposed.dao.IntEntityClass
import org.jetbrains.exposed.dao.id.EntityID

class StreakEntity(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<StreakEntity>(StreakTable)

    var maxStreak by StreakTable.maxStreak
    var currentStreak by StreakTable.currentStreak
    var lastActivity by StreakTable.lastActivity

    var user by UserEntity referencedOn StreakTable.userId
}

class UserEntity(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<UserEntity>(UserTable)

    var name by UserTable.name
    var email by UserTable.email
    var password by UserTable.password

    private val streaks by StreakEntity referrersOn  StreakTable.userId
    val streak: StreakEntity? get() = streaks.firstOrNull()

    val courses by UserCourseEntity referrersOn UserCourseTable.userId
    val moduleProgresses by ModuleProgressEntity referrersOn ModuleProgressTable.userId
}

class CourseTypesEntity(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<CourseTypesEntity>(CourseTypesTable)

    var name by CourseTypesTable.name
    var description by CourseTypesTable.description
    var color by CourseTypesTable.color

    val courses by CourseEntity referrersOn CourseTable.typeId
}

class CourseEntity(id: EntityID<Int>) : IntEntity(id) {
    companion object: IntEntityClass<CourseEntity>(CourseTable)
    var title by CourseTable.title
    var description by CourseTable.description
    var difficulty by CourseTable.difficulty
    var likeCount by CourseTable.likeCount
    var createdAt by CourseTable.createdAt

    var type by CourseTypesEntity referencedOn CourseTable.typeId
    val modules by ModuleEntity referrersOn ModuleTable.courseId
}

class UserCourseEntity(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<UserCourseEntity>(UserCourseTable)
    var status by UserCourseTable.status
    var createdAt by UserCourseTable.createdAt

    var user by UserEntity referencedOn UserCourseTable.userId
    var course by CourseEntity referencedOn UserCourseTable.courseId
}

class ModuleEntity(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<ModuleEntity>(ModuleTable)

    var title by ModuleTable.title
    var description by ModuleTable.description
    var serialNumber by ModuleTable.serialNumber
    var workHours by ModuleTable.workHours
    var theory by ModuleTable.theory

    var course by CourseEntity referencedOn ModuleTable.courseId
    val practices by PracticeEntity referrersOn PracticeTable.moduleId
}

class ModuleProgressEntity(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<ModuleProgressEntity>(ModuleProgressTable)

    var status by ModuleProgressTable.status

    var user by UserEntity referencedOn ModuleProgressTable.userId
    var module by ModuleEntity referencedOn ModuleProgressTable.moduleId
}

class PracticeEntity(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<PracticeEntity>(PracticeTable)
    var type by PracticeTable.type
    var serialNumber by PracticeTable.serialNumber

    val module by ModuleEntity referencedOn PracticeTable.moduleId
}
