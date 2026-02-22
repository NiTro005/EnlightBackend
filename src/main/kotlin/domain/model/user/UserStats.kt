package domain.model.user

data class UserStats(
    val streak: UserStreak,
    val completeCourseCount: Int,
    val completeModulesCount: Int,
    val favoritesCourseTypes: List<String>
)