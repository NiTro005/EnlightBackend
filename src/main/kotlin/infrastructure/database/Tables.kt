package infrastructure.database

import domain.model.ai.ModuleTheory
import kotlinx.serialization.json.Json
import org.jetbrains.exposed.dao.id.IntIdTable
import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.javatime.CurrentDateTime
import org.jetbrains.exposed.sql.javatime.datetime
import org.jetbrains.exposed.sql.json.json

enum class CourseStatus {
    NOT_STARTED, IN_PROGRESS, COMPLETED
}

enum class CourseTypes {
    MENTAL, PHYSICAL, FINANCIAL, SOCIAL, CREATIVE, LIFESTYLE, EDUCATION
}

enum class ModuleProgressStatus {
    LOCKED, AVAILABLE, IN_PROGRESS, COMPLETED
}

enum class PracticeType {
    QUIZ, CODING, ESSAY
}

enum class DifficultyType {
    EASY, MEDIUM, HARD
}


object UserTable : IntIdTable() {
    val name = varchar("name", 255)
    val email = varchar("email", 255).uniqueIndex()
    val password = varchar("password", 255)
}

object StreakTable: IntIdTable() {
    val userId = reference("user_id", UserTable.id,
        onDelete = ReferenceOption.CASCADE).uniqueIndex()
    val maxStreak = integer("max_streak").default(0)
    val currentStreak = integer("current_streak").default(0)
    val lastActivity = datetime("last_activity_date").defaultExpression(CurrentDateTime)
}

object CourseTypesTable: IntIdTable() {
    val name = enumeration("name", CourseTypes::class).uniqueIndex()
    val description = text("description").nullable()
    val color = varchar("color", 255)
}

object CourseTable: IntIdTable() {
    val title = varchar("title", 255)
    val typeId = reference("type_id", CourseTypesTable.id)
    val difficulty = enumeration<DifficultyType>("difficulty")
    val description = text("description")
    val likeCount = integer("like_count").default(0)
    val createdAt = datetime("created_at").defaultExpression(CurrentDateTime)
}

object UserCourseTable: IntIdTable() {
    val userId = reference("user_id", UserTable.id)
    val courseId = reference("course_id", CourseTable.id)
    val status = enumeration<CourseStatus>("status")
    val createdAt = datetime("created_at").defaultExpression(CurrentDateTime)

    init {
        uniqueIndex(courseId, userId)
    }
}

object ModuleTable: IntIdTable() {
    val courseId = reference("course_id", CourseTable.id, ReferenceOption.CASCADE)
    val title = varchar("title", 255)
    val description = text("description")
    val serialNumber = integer("serial_number")
    val theory = json<ModuleTheory>("theory", Json)
    val workHours = integer("work_hours")

    init {
        uniqueIndex(courseId, serialNumber)
    }
}

object ModuleProgressTable: IntIdTable() {
    val moduleId = reference("module_id", ModuleTable.id)
    val userId = reference("user_id", UserTable.id)
    val status = enumeration<ModuleProgressStatus>("status")

    init {
        uniqueIndex(moduleId, userId)
    }
}

object PracticeTable: IntIdTable() {
    val type = enumeration<PracticeType>("type")
    val serialNumber = integer("serial_number")
    //val content = json<TODO()>("content")
    val moduleId = reference("module_id", ModuleTable.id, ReferenceOption.CASCADE)
}