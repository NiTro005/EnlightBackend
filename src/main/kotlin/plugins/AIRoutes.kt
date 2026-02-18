package plugins

import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.http.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import config.AppConfig
import models.*
import repository.GigaChatRepositoryImpl
import repository.TokenManager
fun Application.configureAIRoutes() {
    val appConfig = AppConfig.fromEnv()
    val client = AppConfig.createHttpClient()

    val tokenManager = TokenManager(
        client = client,
        authUrl = appConfig.gigachat.authUrl,
        authorizationKey = appConfig.gigachat.authorizationKey
    )


    routing {
        get("/api/ai/test") {
            call.respondText("AI модуль работает!")
        }

        get("/api/ai/models") {
            try {
                val token = tokenManager.getAccessToken()

                val response: HttpResponse = client.get("${appConfig.gigachat.apiUrl}/models") {
                    bearerAuth(token)
                }

                val body = response.bodyAsText()
                println("=== СПИСОК МОДЕЛЕЙ ===")
                println(body)

                call.respondText(body, ContentType.Application.Json)
            } catch (e: Exception) {
                call.respondText("Ошибка: ${e.message}")
            }
        }

        post("/api/ai/generate") {
            try {
                println("=== Получен запрос на генерацию курса ===")
                val request = call.receive<GenerateCourseRequest>()
                println("Цель пользователя: ${request.userGoal}")

                // Получаем свежий токен
                val token = tokenManager.getAccessToken()

                // Создаём новый репозиторий с актуальным токеном
                val repoWithToken = GigaChatRepositoryImpl(
                    client = client,
                    apiUrl = appConfig.gigachat.apiUrl,
                    accessToken = token
                )

                val courseStructure = repoWithToken.generateCourse(request.userGoal)
                println("Курс успешно сгенерирован")

                call.respond(GenerateCourseResponse(
                    success = true,
                    data = courseStructure
                ))
            } catch (e: Exception) {
                println("!!! ОШИБКА: ${e.message}")
                e.printStackTrace()
                call.respond(GenerateCourseResponse(
                    success = false,
                    message = "Ошибка: ${e.message}"
                ))
            }
        }
    }
}