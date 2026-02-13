import api.routes.main
import io.ktor.server.application.Application
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty

fun main() {
    val port = System.getenv("PORT")?.toInt() ?: 8080
    val host = System.getenv("HOST") ?: "localhost"
    val server = embeddedServer(Netty, port, host, module = Application::main)
    server.start(wait = true)
}
