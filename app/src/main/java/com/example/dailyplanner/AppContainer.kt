package com.example.dailyplanner

import android.content.Context
import com.example.dailyplanner.data.local.DailyPlannerDatabase
import com.example.dailyplanner.data.repository.TaskRepository
import com.example.dailyplanner.data.repository.TaskRepositoryImpl
import com.example.dailyplanner.data.service.TaskSeedService

class AppContainer(context: Context) {
    private val database = DailyPlannerDatabase.getDatabase(context)
    private val taskSeedService = TaskSeedService(context.assets)

    val taskRepository: TaskRepository = TaskRepositoryImpl(
        taskDao = database.taskDao(),
        taskSeedService = taskSeedService,
    )
}
