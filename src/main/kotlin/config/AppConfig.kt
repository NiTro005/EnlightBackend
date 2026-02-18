package config
import io.ktor.client.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import kotlinx.serialization.json.Json
data class AppConfig(
    val database: DatabaseConfig,
    val gigachat: GigaChatConfig
) {
    companion object {
        fun fromEnv(): AppConfig {
            val dotenv = System.getenv()
                return AppConfig(
                    database = DatabaseConfig(
                        url = dotenv["DB_URL"] ?:"jdbc:postgresql://localhost:5432/postgres",
                        driver = dotenv["DB_DRIVER"] ?: "org.postgresql.Driver",
                        username = dotenv["DB_USERNAME"] ?: "postgres",
                        password = dotenv["DB_PASSWORD"] ?: "postgres",
                        maxPoolSize = dotenv["DB_MAX_POOL_SIZE"]?.toInt() ?: 10,
                    ),
                    gigachat = GigaChatConfig(
                        apiUrl = dotenv["GIGACHAT_API_URL"]
                            ?: "https://gigachat.devices.sberbank.ru/api/v1",
                        authUrl = dotenv["GIGACHAT_AUTH_URL"]
                            ?: "https://ngw.devices.sberbank.ru:9443/api/v2/oauth",
                        authorizationKey = dotenv["GIGACHAT_AUTH_KEY"]
                            ?: "MDE5YzVjODgtMTE1OC03MGQ0LWFhNDItM2FjYTliYTA3NjA5OjVmYjYxNmU3LTBiNWItNGUyNC05MjIzLTU2NmI1ZWQxYjU3Ng=="
                    ).also {
                        println("DEBUG: authorizationKey = ${it.authorizationKey}")
                    }
                )
        }

        fun createHttpClient(): HttpClient {
            return HttpClient(CIO) {
                engine {
                    https {
                        trustManager = object : javax.net.ssl.X509TrustManager {
                            override fun checkClientTrusted(chain: Array<java.security.cert.X509Certificate>, authType: String) {}
                            override fun checkServerTrusted(chain: Array<java.security.cert.X509Certificate>, authType: String) {}
                            override fun getAcceptedIssuers(): Array<java.security.cert.X509Certificate> = arrayOf()
                        }
                    }
                }
                install(io.ktor.client.plugins.contentnegotiation.ContentNegotiation) {
                    json(Json {
                        ignoreUnknownKeys = true
                        prettyPrint = true
                    })
                }
            }
        }
    }
}

data class GigaChatConfig(
    val apiUrl: String,
    val authUrl: String,
    val authorizationKey: String
)