package com.example.dailyplanner.data.repository

import com.example.dailyplanner.data.local.TaskDao
import com.example.dailyplanner.data.local.TaskEntity
import com.example.dailyplanner.data.local.toDomain
import com.example.dailyplanner.data.model.CreateTaskRequest
import com.example.dailyplanner.data.model.Task
import com.example.dailyplanner.data.service.TaskSeedService
import com.example.dailyplanner.util.TimeUtils
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TaskRepositoryImpl(
    private val taskDao: TaskDao,
    private val taskSeedService: TaskSeedService,
) : TaskRepository {

    override fun getTasksForDay(date: LocalDate): Flow<List<Task>> {
        val dayStart = TimeUtils.startOfDayMillis(date)
        val dayEnd = TimeUtils.startOfNextDayMillis(date)

        return taskDao.observeTasksForDay(dayStart, dayEnd)
            .map { entities -> entities.map(TaskEntity::toDomain) }
    }

    override fun getTaskById(taskId: Long): Flow<Task?> {
        return taskDao.observeTaskById(taskId)
            .map { entity -> entity?.toDomain() }
    }

    override suspend fun createTask(request: CreateTaskRequest) {
        taskDao.insert(
            TaskEntity(
                dateStart = request.dateStart,
                dateFinish = request.dateFinish,
                name = request.name.trim(),
                description = request.description.trim(),
            ),
        )
    }

    override suspend fun ensureSeedData() {
        taskSeedService.seedIfNeeded(taskDao)
    }
}
