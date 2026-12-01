package com.example.server

import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import com.example.server.plugins.*

fun main() {
    embeddedServer(Netty, port = 3000, host = "0.0.0.0") {
        configureCORS()
        configureSerialization()
        configureSecurity()
        configureDatabase()
        configureRouting()
    }.start(wait = true)
}