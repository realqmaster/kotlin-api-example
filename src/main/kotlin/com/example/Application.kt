package com.example

import com.example.db.DatabaseConfig
import com.example.di.appModule
import com.example.plugins.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import org.koin.ktor.plugin.Koin
import org.koin.logger.slf4jLogger

/**
 * Main application entry point.
 * Configures Ktor server with all plugins and starts the application.
 */
fun main() {
    embeddedServer(
        Netty,
        port = 8080,
        host = "0.0.0.0",
        module = Application::module
    ).start(wait = true)
}

/**
 * Application configuration module.
 * Sets up database, DI, plugins, and routing.
 */
fun Application.module() {
    // Initialize database
    DatabaseConfig.init()

    // Configure Koin dependency injection
    install(Koin) {
        slf4jLogger()
        modules(appModule)
    }

    // Install plugins
    configureSerialization()
    configureMonitoring()
    configureAuthentication()
    configureErrorHandling()
    configureOpenAPI()
    configureRouting()
}
