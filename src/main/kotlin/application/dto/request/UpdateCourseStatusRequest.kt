package application.dto.request

data class UpdateCourseStatusRequest(
    val userId: Int,
    val courseId: Int,
    val status: String
)
