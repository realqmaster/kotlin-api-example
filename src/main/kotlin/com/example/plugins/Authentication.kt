package com.example.plugins

import io.ktor.server.application.*
import io.ktor.server.auth.*
import org.slf4j.LoggerFactory

/**
 * User principal containing authenticated user information.
 */
data class UserPrincipal(val userCode: String) : Principal

/**
 * Configure authentication for the application.
 * Uses custom header-based authentication with X-User-Code header.
 */
fun Application.configureAuthentication() {
    val logger = LoggerFactory.getLogger("Authentication")

    // Check if authentication is already installed to avoid duplicate plugin errors
    if (pluginOrNull(Authentication) == null) {
        install(Authentication) {
            // Custom authentication provider for X-User-Code header
            bearer("auth-header") {
                authenticate { credential ->
                    val userCode = credential.token

                    // Validate header format
                    if (userCode.isBlank()) {
                        logger.warn("Authentication failed: X-User-Code header is empty or whitespace")
                        null
                    } else {
                        logger.debug("User authenticated: userCode={}", userCode)
                        UserPrincipal(userCode)
                    }
                }
            }
        }

        logger.info("Authentication configured successfully")
    } else {
        logger.debug("Authentication already configured, skipping")
    }
}
