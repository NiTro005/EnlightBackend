package domain.model.user

data class UserStreak(
    val maxStreak: Int,
    val currentStreak: Int,
    val lastActivity: String,
)