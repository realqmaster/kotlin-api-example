package com.example.routes

import com.example.plugins.UserPrincipal
import com.example.plugins.requireRoles
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

/**
 * Demonstration API routes for RBAC functionality.
 * Shows different access levels and public vs protected endpoints.
 */
fun Route.demoRoutes() {

    route("/public") {
        // Public endpoint - no authentication required
        get("/info") {
            call.respond(
                mapOf(
                    "message" to "This is a public endpoint",
                    "access" to "open",
                    "description" to "Anyone can access this endpoint without authentication"
                )
            )
        }
    }

    route("/demo") {
        // Admin-only endpoint
        requireRoles("admin") {
            get("/admin") {
                val principal = call.principal<UserPrincipal>()
                call.respond(
                    mapOf(
                        "message" to "Welcome to the admin dashboard",
                        "access" to "admin-only",
                        "userCode" to principal?.userCode,
                        "description" to "This endpoint requires the 'admin' role"
                    )
                )
            }
        }

        // Moderator-only endpoint
        requireRoles("moderator") {
            get("/moderator") {
                val principal = call.principal<UserPrincipal>()
                call.respond(
                    mapOf(
                        "message" to "Welcome to the moderator panel",
                        "access" to "moderator-only",
                        "userCode" to principal?.userCode,
                        "description" to "This endpoint requires the 'moderator' role"
                    )
                )
            }
        }

        // User-only endpoint
        requireRoles("user") {
            get("/user") {
                val principal = call.principal<UserPrincipal>()
                call.respond(
                    mapOf(
                        "message" to "Welcome to your user profile",
                        "access" to "user-only",
                        "userCode" to principal?.userCode,
                        "description" to "This endpoint requires the 'user' role"
                    )
                )
            }
        }

        // Multi-role endpoint (admin or moderator)
        requireRoles("admin", "moderator") {
            get("/management") {
                val principal = call.principal<UserPrincipal>()
                call.respond(
                    mapOf(
                        "message" to "Welcome to the management console",
                        "access" to "admin or moderator",
                        "userCode" to principal?.userCode,
                        "description" to "This endpoint requires either 'admin' or 'moderator' role"
                    )
                )
            }
        }
    }
}
