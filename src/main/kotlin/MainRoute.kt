import io.ktor.server.application.Application
import plugins.configureRouting
import plugins.configureAIRoutes
import plugins.configureSerialization

fun Application.main() {
    configureSerialization()
    configureRouting()
    configureAIRoutes()
}