import io.ktor.server.application.Application
import plugins.configureRouting

fun Application.main() {
    configureRouting()
}