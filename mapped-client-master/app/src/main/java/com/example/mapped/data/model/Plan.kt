package com.example.mapped.data.model

data class Plan(
    val id: Int,
    val title: String,
    val description: String,
    val deadline: String,
    val completionPercent: Int
)