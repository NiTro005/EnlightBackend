package application.dto.request

data class CoursesFiltersRequest(
    val query: String? = null,
    val typeId: Int? = null,
    val difficulty: String? = null
)
