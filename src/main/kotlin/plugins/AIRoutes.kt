package plugins

import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.http.*
import config.AppConfig
import models.*
import repository.OpenRouterRepositoryImpl

fun Application.configureAIRoutes() {
    val appConfig = AppConfig.fromEnv()
    println("Ключ из конфига: ${appConfig.openRouter.apiKey.take(10)}...")
    val client = AppConfig.createHttpClient()

    val OpenRouterRepository = OpenRouterRepositoryImpl(
        client = client,
        apiKey = appConfig.openRouter.apiKey
    )

    routing {
        get("/api/ai/test") {
            call.respondText("AI модуль работает!")
        }

        post("/api/ai/generate") {
            try {
                println("=== Получен запрос на генерацию курса ===")
                val request = call.receive<GenerateCourseRequest>()
                println("Цель пользователя: ${request.userGoal}")

                val courseStructure = OpenRouterRepository.generateCourse(request.userGoal)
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