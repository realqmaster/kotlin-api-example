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

// Error message constants
private const val ERROR_USER_CODE_REQUIRED = "User code is required"
private const val ERROR_USER_CODE_BLANK = "User code cannot be blank"
private const val ERROR_ROLE_NAME_REQUIRED = "Role name is required"
private const val ERROR_ROLE_NAME_BLANK = "Role name cannot be blank"

/**
 * Validates and retrieves user code from path parameters.
 * Returns null if validation fails and responds with appropriate error.
 */
private suspend fun ApplicationCall.getValidatedUserCode(): String? {
    val userCode = parameters["userCode"]
    if (userCode == null) {
        respond(HttpStatusCode.BadRequest, mapOf("error" to ERROR_USER_CODE_REQUIRED))
        return null
    }
    if (userCode.isBlank()) {
        respond(HttpStatusCode.BadRequest, mapOf("error" to ERROR_USER_CODE_BLANK))
        return null
    }
    return userCode
}

/**
 * Validates and retrieves role name from path parameters.
 * Returns null if validation fails and responds with appropriate error.
 */
private suspend fun ApplicationCall.getValidatedRoleName(): String? {
    val roleName = parameters["roleName"]
    if (roleName == null) {
        respond(HttpStatusCode.BadRequest, mapOf("error" to ERROR_ROLE_NAME_REQUIRED))
        return null
    }
    if (roleName.isBlank()) {
        respond(HttpStatusCode.BadRequest, mapOf("error" to ERROR_ROLE_NAME_BLANK))
        return null
    }
    return roleName
}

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
                val userCode = call.getValidatedUserCode() ?: return@get

                val roles = authService.getUserRoles(userCode)
                call.respond(UserRolesResponse(userCode = userCode, roles = roles))
            }
        }

        // POST /users/{userCode}/roles - Assign role to user (admin only)
        requireRoles("admin") {
            post {
                val userCode = call.getValidatedUserCode() ?: return@post

                val request = call.receive<AssignRoleRequest>()

                if (request.roleName.isBlank()) {
                    return@post call.respond(HttpStatusCode.BadRequest, mapOf("error" to ERROR_ROLE_NAME_BLANK))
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
                val userCode = call.getValidatedUserCode() ?: return@delete
                val roleName = call.getValidatedRoleName() ?: return@delete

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
