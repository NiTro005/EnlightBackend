package presentation.controllers

import domain.service.ModuleProgressService
import domain.service.UserCourseService

class ProgressController(
    private val courseProgressService: UserCourseService,
    private val moduleProgressService: ModuleProgressService
) {
}