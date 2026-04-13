package com.example.dailyplanner.data.repository

import com.example.dailyplanner.data.model.CreateTaskRequest
import com.example.dailyplanner.data.model.Task
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun getTasksForDay(date: LocalDate): Flow<List<Task>>
    fun getTaskById(taskId: Long): Flow<Task?>
    suspend fun createTask(request: CreateTaskRequest)
    suspend fun ensureSeedData()
}
