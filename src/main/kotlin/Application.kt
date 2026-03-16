import config.AppConfig
import config.configureRouting
import config.configureSerialization
import config.configureStatusPages
import config.di.configureDependencies
import infrastructure.database.DatabaseFactory
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationStopped
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty

fun main() {
    val port = System.getenv("PORT")?.toInt() ?: 8080
    val host = System.getenv("HOST") ?: "localhost"
    val server = embeddedServer(Netty, port, host, module = Application::module)
    server.start(wait = true)
}

fun Application.module() {
    val appConfig = AppConfig.fromEnv()

    DatabaseFactory.create(appConfig.database, true)

    configureSerialization()
    configureStatusPages()

    val container = configureDependencies(appConfig.openRouter)
    configureRouting(container)
}
