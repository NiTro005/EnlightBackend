package domain.service

import application.dto.request.EnrollRequest

interface EnrollService {
    suspend fun enroll(courseId: Int, userId: Int)
    suspend fun unenroll(courseId: Int, userId: Int)
}