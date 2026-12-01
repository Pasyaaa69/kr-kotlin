package com.example.mapped.data.network

import com.example.mapped.data.model.Plan
import com.example.mapped.utils.TokenManager
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.cio.*  // Импортируем CIO движок
import io.ktor.client.plugins.*
import io.ktor.client.plugins.auth.*
import io.ktor.client.plugins.auth.providers.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import java.util.concurrent.TimeUnit

class ApiService(private val client: HttpClient) {

    companion object {
        // Используйте IP вашего компьютера
        private const val BASE_URL = "http://localhost:3000"

        fun create(): ApiService {
            // Используем CIO движок вместо Android движка
            val client = HttpClient(CIO) {
                // Устанавливаем таймауты
                install(HttpTimeout) {
                    requestTimeoutMillis = 30000
                    connectTimeoutMillis = 30000
                    socketTimeoutMillis = 30000
                }

                install(ContentNegotiation) {
                    json(Json {
                        ignoreUnknownKeys = true
                        isLenient = true
                    })
                }

                install(Auth) {
                    bearer {
                        loadTokens {
                            val token = TokenManager.getTokenSync()
                            BearerTokens(token ?: "", "")
                        }
                    }
                }

                // Дополнительные настройки для CIO
                engine {
                    maxConnectionsCount = 10
                    endpoint {
                        connectTimeout = 30000
                        requestTimeout = 30000
                        socketTimeout = 30000
                    }
                }
            }
            return ApiService(client)
        }
    }

    suspend fun register(username: String, password: String): Boolean {
        return try {
            println("=== REGISTER REQUEST ===")
            println("URL: $BASE_URL/auth/register")
            println("Username: $username")

            val response = client.post("$BASE_URL/auth/register") {
                contentType(ContentType.Application.Json)
                setBody(mapOf("username" to username, "password" to password))
            }

            val success = response.status == HttpStatusCode.Created
            if (success) {
                println("✅ Registration successful")
            } else {
                println("❌ Registration failed: ${response.status}")
            }
            success
        } catch (e: Exception) {
            println("❌ REGISTER ERROR: ${e.message}")
            e.printStackTrace()
            false
        }
    }

    suspend fun login(username: String, password: String): String? {
        return try {
            println("=== LOGIN REQUEST ===")
            println("URL: $BASE_URL/auth/login")
            println("Username: $username")

            val response = client.post("$BASE_URL/auth/login") {
                contentType(ContentType.Application.Json)
                setBody(mapOf("username" to username, "password" to password))
            }

            if (response.status == HttpStatusCode.OK) {
                val token = response.body<Map<String, String>>()["token"]
                println("✅ Login successful")
                token
            } else {
                println("❌ Login failed: ${response.status}")
                null
            }
        } catch (e: Exception) {
            println("❌ LOGIN ERROR: ${e.message}")
            e.printStackTrace()
            null
        }
    }

    suspend fun fetchPlans(): List<Plan> {
        return try {
            val response = client.get("$BASE_URL/plans")
            println("FETCH PLANS status: ${response.status}")
            response.body()
        } catch (e: Exception) {
            println("FETCH PLANS ERROR: ${e.message}")
            emptyList()
        }
    }
}