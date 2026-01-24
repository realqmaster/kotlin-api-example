package com.example.plugins

import com.example.routes.demoRoutes
import com.example.routes.roleRoutes
import com.example.routes.userRoutes
import io.ktor.server.application.*
import io.ktor.server.routing.*

/**
 * Configure application routing.
 */
fun Application.configureRouting() {
    routing {
        route("/api") {
            userRoutes()
            roleRoutes()
        }
        demoRoutes()
    }
}
