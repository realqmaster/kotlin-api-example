package com.example.plugins

import com.example.routes.userRoutes
import io.ktor.server.application.*
import io.ktor.server.routing.*

/**
 * Configure application routing.
 */
fun Application.configureRouting() {
    routing {
        userRoutes()
    }
}
