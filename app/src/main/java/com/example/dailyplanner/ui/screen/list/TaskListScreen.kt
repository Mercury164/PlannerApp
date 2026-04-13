package com.example.dailyplanner.ui.screen.list

import android.widget.CalendarView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dailyplanner.data.model.Task
import com.example.dailyplanner.data.repository.TaskRepository
import com.example.dailyplanner.util.TimeUtils
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(
    repository: TaskRepository,
    onCreateClick: () -> Unit,
    onTaskClick: (Long) -> Unit,
) {
    val viewModel: TaskListViewModel = viewModel(
        factory = TaskListViewModelFactory(repository),
    )
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Ежедневник") },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onCreateClick) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Создать дело",
                )
            }
        },
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            DayCalendar(
                selectedDate = uiState.selectedDate,
                onDateSelected = viewModel::onDateSelected,
            )

            Text(
                text = "Выбранный день: ${uiState.selectedDate.dayOfMonth}.${uiState.selectedDate.monthValue}.${uiState.selectedDate.year}",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )

            if (uiState.tasks.isEmpty()) {
                Text(
                    text = "На выбранный день дел пока нет.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }

            HorizontalDivider()

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 96.dp),
            ) {
                items((0..23).toList()) { hour ->
                    val slotStart = uiState.selectedDate.atTime(hour, 0)
                        .atZone(ZoneId.systemDefault())
                        .toInstant()
                        .toEpochMilli()
                    val slotEnd = uiState.selectedDate.atTime(hour, 0)
                        .plusHours(1)
                        .atZone(ZoneId.systemDefault())
                        .toInstant()
                        .toEpochMilli()

                    val hourTasks = uiState.tasks.filter { task ->
                        TimeUtils.overlaps(
                            firstStartMillis = task.dateStart,
                            firstEndMillis = task.dateFinish,
                            secondStartMillis = slotStart,
                            secondEndMillis = slotEnd,
                        )
                    }

                    HourSlotRow(
                        hour = hour,
                        tasks = hourTasks,
                        onTaskClick = onTaskClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun DayCalendar(
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
) {
    AndroidView(
        modifier = Modifier
            .fillMaxWidth()
            .height(320.dp),
        factory = { context ->
            CalendarView(context).apply {
                date = TimeUtils.startOfDayMillis(selectedDate)
                setOnDateChangeListener { _, year, month, dayOfMonth ->
                    onDateSelected(LocalDate.of(year, month + 1, dayOfMonth))
                }
            }
        },
        update = { view ->
            val selectedMillis = TimeUtils.startOfDayMillis(selectedDate)
            if (view.date != selectedMillis) {
                view.date = selectedMillis
            }
        },
    )
}

@Composable
private fun HourSlotRow(
    hour: Int,
    tasks: List<Task>,
    onTaskClick: (Long) -> Unit,
) {
    val slotLabel = "%02d:00 - %02d:00".format(hour, (hour + 1) % 24)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            Text(
                text = slotLabel,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.width(94.dp),
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (tasks.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                    ) {
                        HorizontalDivider(modifier = Modifier.align(Alignment.Center))
                    }
                } else {
                    tasks.forEach { task ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onTaskClick(task.id) },
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            ),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = task.name,
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = TimeUtils.formatTimeRange(task.dateStart, task.dateFinish),
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
