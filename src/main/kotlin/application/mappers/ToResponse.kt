package application.mappers

import application.dto.response.CourseResponse
import application.dto.response.CourseTypeResponse
import application.dto.response.ModuleResponse
import domain.model.course.Course
import domain.model.course.CourseType
import domain.model.course.Module

fun Course.toResponse(): CourseResponse =
    CourseResponse(
        id = this.id,
        title = this.title,
        description = this.description,
        difficulty = this.difficulty.name,
        type = this.type.toResponse(),
    )

fun CourseType.toResponse(): CourseTypeResponse =
    CourseTypeResponse(
        id = this.id,
        name = this.name,
        description = this.description,
        color = this.color
    )

fun Module.toResponse(): ModuleResponse =
    ModuleResponse(
        id = this.id,
        title = this.title,
        description = this.description,
        serialNumber = this.serialNumber,
        workHours = this.workHours
    )