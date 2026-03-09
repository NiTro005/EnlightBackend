package presentation.controllers

import application.dto.request.UserCourseDataRequest
import domain.service.ModuleProgressService
import domain.service.UserCourseService

class ProgressController(
    private val courseProgressService: UserCourseService,
    private val moduleProgressService: ModuleProgressService
) {
    suspend fun getCourseProgress(courseRequest: UserCourseDataRequest) {

    }

}