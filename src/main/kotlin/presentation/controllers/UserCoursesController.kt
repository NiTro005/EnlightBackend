package presentation.controllers

import domain.service.EnrollService
import domain.service.UserCourseService

class UserCoursesController(
    private val userCourseService: UserCourseService,
    private val enrollService: EnrollService
) {

}