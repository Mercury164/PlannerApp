package com.example.dailyplanner.ui.screen.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dailyplanner.data.repository.TaskRepository
import com.example.dailyplanner.util.TimeUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailScreen(
    repository: TaskRepository,
    taskId: Long,
    onBackClick: () -> Unit,
) {
    val viewModel: TaskDetailViewModel = viewModel(
        key = "task_detail_$taskId",
        factory = TaskDetailViewModelFactory(
            repository = repository,
            taskId = taskId,
        ),
    )
    val task by viewModel.task.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Описание дела") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowBack,
                            contentDescription = "Назад",
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        if (task == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
            ) {
                Text(
                    text = "Дело не найдено.",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        } else {
            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        text = task!!.name,
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    DetailItem(
                        title = "Дата",
                        value = TimeUtils.formatDate(task!!.dateStart),
                    )
                    DetailItem(
                        title = "Время",
                        value = TimeUtils.formatTimeRange(task!!.dateStart, task!!.dateFinish),
                    )
                    DetailItem(
                        title = "Описание",
                        value = task!!.description.ifBlank { "Описание не указано" },
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailItem(
    title: String,
    value: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}
