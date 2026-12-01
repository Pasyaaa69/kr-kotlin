package com.example.server.routes

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.sql.transactions.transaction
import org.mindrot.jbcrypt.BCrypt
import com.example.server.data.UserTable
import com.example.server.plugins.generateToken
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.select

@Serializable
data class RegistrationRequest(val username: String, val password: String)

@Serializable
data class LoginRequest(val username: String, val password: String)

fun Route.authRoutes() {
    route("/auth") {
        post("/register") {
            try {
                // Читаем тело ЗА ОДИН РАЗ
                val req = call.receive<RegistrationRequest>()
                println("Registration attempt: username=${req.username}, password=${req.password}")

                // Проверяем, не существует ли пользователь
                val existingUser = transaction {
                    UserTable.select { UserTable.username eq req.username }.singleOrNull()
                }

                if (existingUser != null) {
                    println("User already exists: ${req.username}")
                    call.respond(HttpStatusCode.Conflict, mapOf("error" to "Username already exists"))
                    return@post
                }

                val hashed = BCrypt.hashpw(req.password, BCrypt.gensalt())

                val userId = transaction {
                    UserTable.insert {
                        it[username] = req.username
                        it[passwordHash] = hashed
                    } get UserTable.id
                }

                println("User registered successfully: ${req.username} with id $userId")
                call.respond(HttpStatusCode.Created, mapOf("message" to "User created"))
            } catch (e: Exception) {
                println("Registration error: ${e.message}")
                e.printStackTrace()
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid request: ${e.message}"))
            }
        }

        post("/login") {
            try {
                val req = call.receive<LoginRequest>()
                println("Login attempt: ${req.username}")

                val user = transaction {
                    UserTable.select { UserTable.username eq req.username }.singleOrNull()
                }

                if (user != null && BCrypt.checkpw(req.password, user[UserTable.passwordHash])) {
                    val token = generateToken(user[UserTable.id])
                    println("Login successful: ${req.username}")
                    call.respond(mapOf("token" to token))
                } else {
                    println("Login failed: ${req.username}")
                    call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "Invalid credentials"))
                }
            } catch (e: Exception) {
                println("Login error: ${e.message}")
                e.printStackTrace()
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid request: ${e.message}"))
            }
        }
    }
}