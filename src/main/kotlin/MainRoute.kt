import io.ktor.server.application.Application
import plugins.configureRouting
import plugins.configureAIRoutes
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.plugins.contentnegotiation.*
import kotlinx.serialization.json.Json
import plugins.configureSerialization

fun Application.main() {
    configureSerialization()
    configureRouting()
    configureAIRoutes()
}