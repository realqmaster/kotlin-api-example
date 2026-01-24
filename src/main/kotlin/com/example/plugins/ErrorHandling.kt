package com.example.plugins

import com.example.dto.ErrorResponse
import com.example.exceptions.ForbiddenException
import com.example.exceptions.UnauthorizedException
import com.example.exceptions.UserNotFoundException
import com.example.exceptions.ValidationException
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*
import org.slf4j.LoggerFactory
import java.time.Instant

/**
 * Configure centralized error handling using StatusPages plugin.
 */
fun Application.configureErrorHandling() {
    val logger = LoggerFactory.getLogger("ErrorHandling")

    pluginOrNull(StatusPages) ?: install(StatusPages) {
        exception<UnauthorizedException> { call, cause ->
            logger.warn("Unauthorized access attempt: {}", cause.message)
            call.respond(
                HttpStatusCode.Unauthorized,
                ErrorResponse(
                    error = "Unauthorized",
                    message = cause.message ?: "Authentication required",
                    timestamp = Instant.now().toString()
                )
            )
        }

        exception<ForbiddenException> { call, cause ->
            logger.warn("Forbidden access attempt: {}", cause.message)
            call.respond(
                HttpStatusCode.Forbidden,
                ErrorResponse(
                    error = "Forbidden",
                    message = cause.message ?: "Insufficient permissions",
                    timestamp = Instant.now().toString()
                )
            )
        }

        exception<UserNotFoundException> { call, cause ->
            logger.warn("User not found: {}", cause.message)
            call.respond(
                HttpStatusCode.NotFound,
                ErrorResponse(
                    error = "UserNotFound",
                    message = cause.message ?: "User not found",
                    timestamp = Instant.now().toString()
                )
            )
        }

        exception<ValidationException> { call, cause ->
            logger.warn("Validation error: {}", cause.message)
            call.respond(
                HttpStatusCode.BadRequest,
                ErrorResponse(
                    error = "ValidationError",
                    message = cause.message ?: "Validation failed",
                    timestamp = Instant.now().toString()
                )
            )
        }

        exception<IllegalArgumentException> { call, cause ->
            logger.warn("Invalid argument: {}", cause.message)
            call.respond(
                HttpStatusCode.BadRequest,
                ErrorResponse(
                    error = "InvalidArgument",
                    message = cause.message ?: "Invalid request",
                    timestamp = Instant.now().toString()
                )
            )
        }

        exception<Throwable> { call, cause ->
            logger.error("Unhandled exception", cause)
            call.respond(
                HttpStatusCode.InternalServerError,
                ErrorResponse(
                    error = "InternalServerError",
                    message = "An unexpected error occurred",
                    timestamp = Instant.now().toString()
                )
            )
        }
    }
}
