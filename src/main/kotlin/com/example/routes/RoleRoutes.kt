package com.example.routes

import com.example.dto.AssignRoleRequest
import com.example.dto.UserRolesResponse
import com.example.plugins.requireRoles
import com.example.services.AuthorizationService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.koin.ktor.ext.inject

/**
 * Role management API routes.
 * Implements endpoints for viewing and managing user role assignments.
 * All endpoints require admin role.
 */
fun Route.roleRoutes() {
    val authService by inject<AuthorizationService>()

    route("/users/{userCode}/roles") {

        // GET /users/{userCode}/roles - Get user's roles (admin only)
        requireRoles("admin") {
            get {
                val userCode = call.parameters["userCode"]
                    ?: return@get call.respond(HttpStatusCode.BadRequest, mapOf("error" to "User code is required"))

                if (userCode.isBlank()) {
                    return@get call.respond(HttpStatusCode.BadRequest, mapOf("error" to "User code cannot be blank"))
                }

                val roles = authService.getUserRoles(userCode)
                call.respond(UserRolesResponse(userCode = userCode, roles = roles))
            }
        }

        // POST /users/{userCode}/roles - Assign role to user (admin only)
        requireRoles("admin") {
            post {
                val userCode = call.parameters["userCode"]
                    ?: return@post call.respond(HttpStatusCode.BadRequest, mapOf("error" to "User code is required"))

                if (userCode.isBlank()) {
                    return@post call.respond(HttpStatusCode.BadRequest, mapOf("error" to "User code cannot be blank"))
                }

                val request = call.receive<AssignRoleRequest>()

                if (request.roleName.isBlank()) {
                    return@post call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Role name cannot be blank"))
                }

                val assigned = authService.assignRole(userCode, request.roleName)

                if (assigned) {
                    call.respond(
                        HttpStatusCode.Created,
                        mapOf(
                            "message" to "Role assigned successfully",
                            "userCode" to userCode,
                            "roleName" to request.roleName
                        )
                    )
                } else {
                    call.respond(
                        HttpStatusCode.OK,
                        mapOf(
                            "message" to "Role already assigned",
                            "userCode" to userCode,
                            "roleName" to request.roleName
                        )
                    )
                }
            }
        }

        // DELETE /users/{userCode}/roles/{roleName} - Remove role from user (admin only)
        requireRoles("admin") {
            delete("/{roleName}") {
                val userCode = call.parameters["userCode"]
                    ?: return@delete call.respond(HttpStatusCode.BadRequest, mapOf("error" to "User code is required"))

                val roleName = call.parameters["roleName"]
                    ?: return@delete call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Role name is required"))

                if (userCode.isBlank()) {
                    return@delete call.respond(HttpStatusCode.BadRequest, mapOf("error" to "User code cannot be blank"))
                }

                if (roleName.isBlank()) {
                    return@delete call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Role name cannot be blank"))
                }

                val removed = authService.removeRole(userCode, roleName)

                if (removed) {
                    call.respond(HttpStatusCode.NoContent)
                } else {
                    call.respond(
                        HttpStatusCode.NotFound,
                        mapOf(
                            "error" to "Role assignment not found",
                            "userCode" to userCode,
                            "roleName" to roleName
                        )
                    )
                }
            }
        }
    }
}
