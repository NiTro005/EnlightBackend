package application.mappers

import application.dto.response.CourseResponse
import application.dto.response.CourseTypeResponse
import application.dto.response.ModuleResponse
import application.dto.response.UserCourseModuleResponse
import application.dto.response.UserCourseResponse
import application.dto.response.UserCourseWithProgressResponse
import domain.model.course.Course
import domain.model.course.CourseType
import domain.model.course.Module
import domain.model.user.UserCourse
import domain.model.user.UserCourseWithProgress
import domain.model.user.UserModule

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

fun UserCourse.toResponse(): UserCourseResponse =
    UserCourseResponse(
        status = this.status.name,
        course = this.course.toResponse()
    )

fun List<UserCourse>.toResponse(): List<UserCourseResponse> =
    this.map { it.toResponse() }

fun UserCourseWithProgress.toResponse(): UserCourseWithProgressResponse =
    UserCourseWithProgressResponse(
        userCourse = this.course.toResponse(),
        progress = this.progress
    )

fun List<UserCourseWithProgress>.toResponse(): List<UserCourseWithProgressResponse> =
    this.map { it.toResponse() }


fun UserModule.toResponse(): UserCourseModuleResponse =
    UserCourseModuleResponse(
        status = this.status.name,
        module = this.module.toResponse()
    )

fun List<UserModule>.toResponse(): List<UserCourseModuleResponse> =
    this.map { it.toResponse() }