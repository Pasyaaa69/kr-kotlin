package com.example.server.plugins

import io.ktor.server.application.*
import io.ktor.server.plugins.cors.routing.*

fun Application.configureCORS() {
    install(CORS) {
        anyHost()
        allowCredentials = true
        allowHeader("Authorization")
        allowHeader("Content-Type")
    }
}
