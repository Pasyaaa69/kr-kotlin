package com.example.server.routes

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.sql.transactions.transaction
import com.example.server.data.PlanTable
import org.jetbrains.exposed.sql.selectAll

fun Route.planRoutes() {
    authenticate("auth-jwt") {
        get("/plans") {
            val plans = transaction {
                PlanTable.selectAll().map {
                    PlanResponse(
                        id = it[PlanTable.id],
                        title = it[PlanTable.title],
                        description = it[PlanTable.description],
                        deadline = it[PlanTable.deadline],
                        completionPercent = it[PlanTable.completionPercent]
                    )
                }
            }
            call.respond(plans)
        }
    }
}

data class PlanResponse(
    val id: Int,
    val title: String,
    val description: String,
    val deadline: String,
    val completionPercent: Int
)
