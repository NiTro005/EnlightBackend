package application.mappers

import application.dto.response.CourseResponse
import application.dto.response.CourseTypeResponse
import application.dto.response.ModuleResponse
import application.dto.response.UserCourseModuleResponse
import application.dto.response.UserCourseResponse
import application.dto.response.UserCourseWithProgressResponse
import application.dto.response.UserResponse
import domain.model.course.Course
import domain.model.course.CourseType
import domain.model.course.Module
import domain.model.user.User
import domain.model.user.UserCourse
import domain.model.user.UserCourseWithProgress
import domain.model.user.UserModule

fun Course.toCourseResponse(): CourseResponse =
    CourseResponse(
        id = this.id,
        title = this.title,
        description = this.description,
        difficulty = this.difficulty.name,
        type = this.type.toTypeResponse(),
    )

fun CourseType.toTypeResponse(): CourseTypeResponse =
    CourseTypeResponse(
        id = this.id,
        name = this.name,
        description = this.description,
        color = this.color
    )

fun Module.toModuleResponse(): ModuleResponse =
    ModuleResponse(
        id = this.id,
        title = this.title,
        description = this.description,
        serialNumber = this.serialNumber,
        workHours = this.workHours
    )

fun UserCourse.toUserCourseResponse(): UserCourseResponse =
    UserCourseResponse(
        status = this.status.name,
        course = this.course.toCourseResponse()
    )

fun List<UserCourse>.toListUserCourseResponse(): List<UserCourseResponse> =
    this.map { it.toUserCourseResponse() }

fun UserCourseWithProgress.toUserCourseWithProgressResponse(): UserCourseWithProgressResponse =
    UserCourseWithProgressResponse(
        userCourse = this.course.toUserCourseResponse(),
        progress = this.progress
    )

fun List<UserCourseWithProgress>.toListUserCourseWithProgressResponse(): List<UserCourseWithProgressResponse> =
    this.map { it.toUserCourseWithProgressResponse() }


fun UserModule.toUserModuleResponse(): UserCourseModuleResponse =
    UserCourseModuleResponse(
        status = this.status.name,
        module = this.module.toModuleResponse()
    )

fun List<UserModule>.toListUserModuleResponse(): List<UserCourseModuleResponse> =
    this.map { it.toUserModuleResponse() }

fun User.toUserResponse(): UserResponse = UserResponse(
    id = this.id,
    name = this.name,
    email = this.email
)