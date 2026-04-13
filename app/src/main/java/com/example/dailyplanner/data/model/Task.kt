package com.example.dailyplanner.data.model

data class Task(
    val id: Long,
    val dateStart: Long,
    val dateFinish: Long,
    val name: String,
    val description: String,
)

data class CreateTaskRequest(
    val dateStart: Long,
    val dateFinish: Long,
    val name: String,
    val description: String,
)
