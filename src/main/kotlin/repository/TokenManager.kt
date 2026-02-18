package repository

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import models.GigaChatTokenResponse
import kotlinx.serialization.json.Json

class TokenManager(
    private val client: HttpClient,
    private val authUrl: String,
    private val authorizationKey: String //  Это key из личного кабинета
) {
    private var cachedToken: String? = null
    private var tokenExpiresAt: Long = 0

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun getAccessToken(): String {
        if (cachedToken != null && System.currentTimeMillis() < tokenExpiresAt) {
            println("Используем закешированный токен")
            return cachedToken!!
        }

        println("Получаем новый токен от GigaChat ")

        val httpResponse: HttpResponse = client.post(authUrl) {
            headers {
                append(HttpHeaders.Authorization, "Basic $authorizationKey")
                append(HttpHeaders.ContentType, "application/x-www-form-urlencoded")
                append(HttpHeaders.Accept, "application/json")
                append("RqUID", java.util.UUID.randomUUID().toString())
            }
            setBody("scope=GIGACHAT_API_PERS")
        }

        val rawResponse = httpResponse.bodyAsText()

        if (httpResponse.status != HttpStatusCode.OK) {
            throw Exception("Ошибка получения токена: ${httpResponse.status} - $rawResponse")
        }

        val response = json.decodeFromString<GigaChatTokenResponse>(rawResponse)

        cachedToken = response.accessToken
        tokenExpiresAt = response.expiresAt

        println("Токен успешно получен! Истекает: $tokenExpiresAt")

        return response.accessToken
    }
}