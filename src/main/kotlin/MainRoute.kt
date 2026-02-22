import io.ktor.server.application.Application
import config.configureRouting

fun Application.main() {
    configureRouting()
}