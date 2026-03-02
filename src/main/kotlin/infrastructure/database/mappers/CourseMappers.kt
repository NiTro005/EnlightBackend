package infrastructure.database.mappers

import domain.model.course.Course
import domain.model.course.CourseType
import domain.model.course.Module
import infrastructure.database.CourseEntity
import infrastructure.database.CourseTypesEntity
import infrastructure.database.ModuleEntity
import infrastructure.database.PracticeTable.type

fun  CourseTypesEntity.toCourseType(): CourseType = CourseType(
    id = id.value,
    description = description,
    color = color,
    name = name.name
)


fun CourseEntity.toCourse(): Course = Course(
        id = id.value,
        title = this.title,
        description = this.description,
        difficulty = this.difficulty,
        type = this.type.toCourseType(),
        likeCount = this.likeCount
)

fun ModuleEntity.toModule(): Module = Module(
    id = id.value,
    title = this.title,
    description = this.description,
    serialNumber = this.serialNumber,
    workHours = this.workHours,
)