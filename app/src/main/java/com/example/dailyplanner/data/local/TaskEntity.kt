package com.example.dailyplanner.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.dailyplanner.data.model.Task

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val dateStart: Long,
    val dateFinish: Long,
    val name: String,
    val description: String,
)

fun TaskEntity.toDomain(): Task = Task(
    id = id,
    dateStart = dateStart,
    dateFinish = dateFinish,
    name = name,
    description = description,
)
