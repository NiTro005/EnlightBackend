package domain.service

import application.dto.request.EnrollRequest

interface EnrollService {
    suspend fun enroll(course: EnrollRequest)
    suspend fun unenroll(course: EnrollRequest)
}