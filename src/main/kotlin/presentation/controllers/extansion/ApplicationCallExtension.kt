package presentation.controllers.extansion

import io.ktor.server.application.ApplicationCall

fun ApplicationCall.getIntParam(name: String): Int =
    parameters[name]?.toIntOrNull()
        ?: throw IllegalArgumentException("$name is required")