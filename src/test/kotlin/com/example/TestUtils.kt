package com.example

import com.example.di.appModule
import com.example.plugins.configureAuthentication
import com.example.plugins.configureErrorHandling
import com.example.plugins.configureSerialization
import com.example.routes.demoRoutes
import com.example.routes.roleRoutes
import com.example.routes.userRoutes
import io.ktor.server.application.*
import io.ktor.server.routing.*
import org.koin.core.context.GlobalContext
import org.koin.ktor.plugin.Koin
import org.koin.logger.slf4jLogger

/**
 * Configure test application with all necessary plugins.
 */
fun Application.configureTestApplication() {
    // Only install Koin if not already started
    if (GlobalContext.getOrNull() == null) {
        install(Koin) {
            slf4jLogger()
            modules(appModule)
        }
    }
    configureSerialization()
    configureAuthentication()
    configureErrorHandling()
    routing {
        userRoutes()
        roleRoutes()
        demoRoutes()
    }
}


