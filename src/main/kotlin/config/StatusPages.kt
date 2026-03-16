package config

import application.services.ai.BannedWordException
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond

fun Application.configureStatusPages() {
    install(StatusPages) {
        exception<IllegalArgumentException> { call, cause ->
            call.respond(
                HttpStatusCode.BadRequest,
                mapOf("error" to "bad_request", "message" to (cause.message ?: "Bad request"))
            )
        }

        exception<NoSuchElementException> { call, cause ->
            call.respond(
                HttpStatusCode.NotFound,
                mapOf("error" to "not_found", "message" to (cause.message ?: "Resource not found"))
            )
        }

        exception<BannedWordException> { call, cause ->
            call.respond(
                HttpStatusCode.BadRequest,
                mapOf(
                    "error" to "banned_content",
                    "message" to (cause.message ?: "Request contains banned content"),
                    "type" to "content_filter_violation"
                )
            )
        }

        exception<IllegalStateException> { call, cause ->
            call.respond(
                HttpStatusCode.Conflict,
                mapOf("error" to "conflict", "message" to (cause.message ?: "Conflict"))
            )
        }

        exception<Throwable> { call, cause ->
            this@configureStatusPages.environment.log.error("Unhandled exception", cause)
            call.respond(
                HttpStatusCode.InternalServerError,
                mapOf("error" to "internal_error", "message" to "Internal server error")
            )
        }
    }
}