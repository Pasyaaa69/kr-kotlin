package com.example.server.plugins

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction
import com.example.server.data.UserTable
import com.example.server.data.PlanTable
import io.ktor.server.application.*
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll

fun Application.configureDatabase() {
    val hikariConfig = HikariConfig().apply {
        jdbcUrl = "jdbc:h2:file:./db/production;DB_CLOSE_DELAY=-1"
        driverClassName = "org.h2.Driver"
        username = "sa"
        password = ""
        maximumPoolSize = 3
        isAutoCommit = false
        transactionIsolation = "TRANSACTION_REPEATABLE_READ"
    }
    val dataSource = HikariDataSource(hikariConfig)
    Database.connect(dataSource)

    transaction {
        SchemaUtils.create(UserTable)
        SchemaUtils.create(PlanTable)
        if (PlanTable.selectAll().empty()) {
            listOf(
                "Сборка двигателя" to 85,
                "Тестирование ПО" to 45,
                "Монтаж панели управления" to 100,
                "Закупка комплектующих" to 20,
                "Обучение персонала" to 60
            ).forEach { (title, percent) ->
                PlanTable.insert {
                    it[PlanTable.title] = title
                    it[PlanTable.description] = "Производственный план по $title"
                    it[deadline] = "2025-06-01"
                    it[completionPercent] = percent
                }
            }
        }
    }
}