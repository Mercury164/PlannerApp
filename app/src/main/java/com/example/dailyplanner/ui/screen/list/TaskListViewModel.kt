package com.example.dailyplanner.ui.screen.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.dailyplanner.data.model.Task
import com.example.dailyplanner.data.repository.TaskRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TaskListUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = true,
)

class TaskListViewModel(
    private val repository: TaskRepository,
) : ViewModel() {

    private val selectedDate = MutableStateFlow(LocalDate.now())
    private val isLoading = MutableStateFlow(true)

    val uiState = selectedDate
        .flatMapLatest { date ->
            repository.getTasksForDay(date).map { tasks ->
                date to tasks
            }
        }
        .combine(isLoading) { (date, tasks), loading ->
            TaskListUiState(
                selectedDate = date,
                tasks = tasks,
                isLoading = loading,
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TaskListUiState(),
        )

    init {
        viewModelScope.launch {
            repository.ensureSeedData()
            isLoading.value = false
        }
    }

    fun onDateSelected(date: LocalDate) {
        selectedDate.value = date
    }
}

class TaskListViewModelFactory(
    private val repository: TaskRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return TaskListViewModel(repository) as T
    }
}
