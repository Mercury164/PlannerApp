package com.example.dailyplanner.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.dailyplanner.data.repository.TaskRepository
import com.example.dailyplanner.ui.screen.create.CreateTaskScreen
import com.example.dailyplanner.ui.screen.detail.TaskDetailScreen
import com.example.dailyplanner.ui.screen.list.TaskListScreen

private sealed interface AppScreen {
    data object List : AppScreen
    data object Create : AppScreen
    data class Detail(val taskId: Long) : AppScreen
}

@Composable
fun DailyPlannerApp(
    repository: TaskRepository,
) {
    var screen by remember { mutableStateOf<AppScreen>(AppScreen.List) }

    when (val currentScreen = screen) {
        AppScreen.List -> {
            TaskListScreen(
                repository = repository,
                onCreateClick = { screen = AppScreen.Create },
                onTaskClick = { taskId -> screen = AppScreen.Detail(taskId) },
            )
        }

        AppScreen.Create -> {
            CreateTaskScreen(
                repository = repository,
                onBackClick = { screen = AppScreen.List },
                onTaskCreated = { screen = AppScreen.List },
            )
        }

        is AppScreen.Detail -> {
            TaskDetailScreen(
                repository = repository,
                taskId = currentScreen.taskId,
                onBackClick = { screen = AppScreen.List },
            )
        }
    }
}
