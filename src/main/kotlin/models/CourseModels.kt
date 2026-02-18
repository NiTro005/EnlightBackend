package models

import kotlinx.serialization.Serializable

// Структура курса от AI
@Serializable
data class AICourseStructure(
    val title: String,
    val description: String,
    val difficulty: String,
    val modules: List<AIModule>
)

@Serializable
data class AIModule(
    val title: String,
    val description: String,
    val workHours: Int,
    val theory: String,
    val videoLinks: List<String> = emptyList()
)

// Запрос от клиента
@Serializable
data class GenerateCourseRequest(
    val userId: Int,
    val userGoal: String
)

// Ответ клиенту
@Serializable
data class GenerateCourseResponse(
    val success: Boolean,
    val data: AICourseStructure? = null,
    val message: String? = null
)