package com.example.server.data

import org.jetbrains.exposed.sql.Table

object PlanTable : Table("plans") {
    val id = integer("id").autoIncrement()
    val title = varchar("title", 100)
    val description = varchar("description", 500)
    val deadline = varchar("deadline", 20)
    val completionPercent = integer("completion_percent")
    override val primaryKey = PrimaryKey(id)
}