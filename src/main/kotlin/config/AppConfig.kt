package config

import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

data class AppConfig(
    val database: DatabaseConfig,
    val openRouter: OpenRouterConfig
) {
    companion object {
        fun fromEnv(): AppConfig {
            val dotenv = System.getenv()
            return AppConfig(
                database = DatabaseConfig(
                    url = dotenv["DB_URL"] ?: "jdbc:postgresql://localhost:5432/postgres",
                    driver = dotenv["DB_DRIVER"] ?: "org.postgresql.Driver",
                    username = dotenv["DB_USERNAME"] ?: "postgres",
                    password = dotenv["DB_PASSWORD"] ?: "postgres",
                    maxPoolSize = dotenv["DB_MAX_POOL_SIZE"]?.toInt() ?: 10,
                ),
                openRouter = OpenRouterConfig(
                    apiKey = dotenv["OPENROUTER_API_KEY"] ?: ""
                )
            )
        }

        fun createHttpClient(): HttpClient {
            return HttpClient(CIO) {
                install(ContentNegotiation) {
                    json(Json { ignoreUnknownKeys = true })
                }
            }
        }
    }
}

data class OpenRouterConfig(
    val apiKey: String
)