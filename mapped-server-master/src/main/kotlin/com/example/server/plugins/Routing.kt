package com.example.server.plugins

import io.ktor.server.application.*
import io.ktor.server.routing.*
import com.example.server.routes.authRoutes
import com.example.server.routes.planRoutes

fun Application.configureRouting() {
    routing {
        authRoutes()
        planRoutes()
    }
}