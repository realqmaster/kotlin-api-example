package com.example.plugins

import com.example.exceptions.ForbiddenException
import com.example.exceptions.UnauthorizedException
import com.example.services.AuthorizationService
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.routing.*
import org.koin.ktor.ext.inject
import org.slf4j.LoggerFactory

private val logger = LoggerFactory.getLogger("Authorization")

/**
 * Extension function to require specific roles for a route.
 * Uses OR logic - user must have at least one of the required roles.
 *
 * @param roles Required roles (user needs at least one)
 * @param build Route configuration block
 */
fun Route.requireRoles(vararg roles: String, build: Route.() -> Unit): Route {
    val authService by inject<AuthorizationService>()

    return authenticate("auth-header") {
        intercept(ApplicationCallPipeline.Call) {
            val principal = call.principal<UserPrincipal>()

            if (principal == null) {
                logger.warn("Authorization check failed: No authenticated user")
                throw UnauthorizedException("Authentication required")
            }

            val userCode = principal.userCode
            val hasPermission = authService.hasAnyRole(userCode, roles.toList())

            if (!hasPermission) {
                logger.warn(
                    "Authorization denied: user={}, requiredRoles={}, endpoint={}",
                    userCode, roles.toList(), call.request.local.uri
                )
                throw ForbiddenException("Insufficient permissions. Required roles: ${roles.joinToString(", ")}")
            }

            logger.debug(
                "Authorization granted: user={}, requiredRoles={}, endpoint={}",
                userCode, roles.toList(), call.request.local.uri
            )
        }

        build()
    }
}

/**
 * Extension function to make a route require authentication but no specific roles.
 * Useful for authenticated-only endpoints.
 *
 * @param build Route configuration block
 */
fun Route.requireAuth(build: Route.() -> Unit): Route {
    return authenticate("auth-header") {
        intercept(ApplicationCallPipeline.Call) {
            val principal = call.principal<UserPrincipal>()

            if (principal == null) {
                logger.warn("Authentication required but not provided")
                throw UnauthorizedException("Authentication required")
            }

            logger.debug("User authenticated: userCode={}", principal.userCode)
        }

        build()
    }
}
