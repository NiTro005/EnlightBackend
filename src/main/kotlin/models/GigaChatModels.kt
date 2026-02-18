package models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

//  Запрос к GigaChat
@Serializable
data class GigaChatRequest(
    val model: String = "GigaChat-2",
    val messages: List<GigaChatMessage>,
    val temperature: Double = 0.7,
    @SerialName("max_tokens")
    val maxTokens: Int = 2000
)

@Serializable
data class GigaChatMessage(
    val role: String,
    val content: String
)

// Ответ от GigaChat
@Serializable
data class GigaChatResponse(
    val choices: List<GigaChatChoice>,
    val created: Long,
    val model: String,
    val usage: GigaChatUsage? = null
)

@Serializable
data class GigaChatChoice(
    val message: GigaChatMessage,
    val index: Int,
    @SerialName("finish_reason")
    val finishReason: String? = null
)

@Serializable
data class GigaChatUsage(
    @SerialName("prompt_tokens")
    val promptTokens: Int,
    @SerialName("completion_tokens")
    val completionTokens: Int,
    @SerialName("total_tokens")
    val totalTokens: Int
)

// Токен авторизации
@Serializable
data class GigaChatTokenResponse(
    @SerialName("access_token")
    val accessToken: String,
    @SerialName("expires_at")
    val expiresAt: Long
)