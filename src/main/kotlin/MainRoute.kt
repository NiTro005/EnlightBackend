import io.ktor.server.application.Application
import config.configureRouting
import config.configureSerialization

fun Application.main() {
    configureRouting()
    configureSerialization()
}