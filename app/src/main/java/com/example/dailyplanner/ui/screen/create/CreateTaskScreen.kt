package com.example.dailyplanner.ui.screen.create

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.dailyplanner.data.model.CreateTaskRequest
import com.example.dailyplanner.data.repository.TaskRepository
import com.example.dailyplanner.util.TimeUtils
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTaskScreen(
    repository: TaskRepository,
    onBackClick: () -> Unit,
    onTaskCreated: () -> Unit,
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var dateEpochDay by rememberSaveable { mutableLongStateOf(LocalDate.now().toEpochDay()) }
    var startMinutes by rememberSaveable { mutableIntStateOf(9 * 60) }
    var endMinutes by rememberSaveable { mutableIntStateOf(10 * 60) }
    var errorText by rememberSaveable { mutableStateOf("") }

    val selectedDate by remember(dateEpochDay) {
        derivedStateOf { LocalDate.ofEpochDay(dateEpochDay) }
    }
    val startTime by remember(startMinutes) {
        derivedStateOf { LocalTime.of(startMinutes / 60, startMinutes % 60) }
    }
    val endTime by remember(endMinutes) {
        derivedStateOf { LocalTime.of(endMinutes / 60, endMinutes % 60) }
    }

    val startMillis by remember(selectedDate, startTime) {
        derivedStateOf {
            selectedDate.atTime(startTime)
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        }
    }
    val endMillis by remember(selectedDate, endTime) {
        derivedStateOf {
            selectedDate.atTime(endTime)
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        }
    }

    val isSaveEnabled by remember(title, startMillis, endMillis) {
        derivedStateOf {
            title.isNotBlank() && TimeUtils.isValidRange(startMillis, endMillis)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Создание дела") },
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
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    errorText = ""
                },
                label = { Text("Название") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Описание") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4,
            )

            OutlinedButton(
                onClick = {
                    DatePickerDialog(
                        context,
                        { _, year, month, dayOfMonth ->
                            dateEpochDay = LocalDate.of(year, month + 1, dayOfMonth).toEpochDay()
                        },
                        selectedDate.year,
                        selectedDate.monthValue - 1,
                        selectedDate.dayOfMonth,
                    ).show()
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = "Дата: ${selectedDate.dayOfMonth}.${selectedDate.monthValue}.${selectedDate.year}")
            }

            OutlinedButton(
                onClick = {
                    TimePickerDialog(
                        context,
                        { _, hourOfDay, minute ->
                            startMinutes = hourOfDay * 60 + minute
                            if (endMinutes <= startMinutes) {
                                endMinutes = minOf(startMinutes + 60, 23 * 60 + 59)
                            }
                            errorText = ""
                        },
                        startTime.hour,
                        startTime.minute,
                        true,
                    ).show()
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = "Начало: ${"%02d:%02d".format(startTime.hour, startTime.minute)}")
            }

            OutlinedButton(
                onClick = {
                    TimePickerDialog(
                        context,
                        { _, hourOfDay, minute ->
                            endMinutes = hourOfDay * 60 + minute
                            errorText = ""
                        },
                        endTime.hour,
                        endTime.minute,
                        true,
                    ).show()
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = "Окончание: ${"%02d:%02d".format(endTime.hour, endTime.minute)}")
            }

            if (errorText.isNotBlank()) {
                Text(
                    text = errorText,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            Button(
                onClick = {
                    if (!TimeUtils.isValidRange(startMillis, endMillis)) {
                        errorText = "Время окончания должно быть позже времени начала."
                        return@Button
                    }

                    coroutineScope.launch {
                        repository.createTask(
                            CreateTaskRequest(
                                dateStart = startMillis,
                                dateFinish = endMillis,
                                name = title,
                                description = description,
                            ),
                        )
                        onTaskCreated()
                    }
                },
                enabled = isSaveEnabled,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = "Сохранить")
            }
        }
    }
}
