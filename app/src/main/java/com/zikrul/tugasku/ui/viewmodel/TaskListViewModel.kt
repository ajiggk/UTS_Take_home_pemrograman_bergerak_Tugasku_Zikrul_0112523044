package com.zikrul.tugasku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zikrul.tugasku.data.local.Task
import com.zikrul.tugasku.data.preferences.UserPreferences
import com.zikrul.tugasku.data.repository.TaskRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * UI STATE layar Daftar Tugas: semua data yang dibutuhkan layar untuk ditampilkan.
 */
data class TaskListUiState(
    val tasks: List<Task> = emptyList(),
    val modeRingkas: Boolean = false,
    val isLoading: Boolean = true
) {
    val jumlahSelesai: Int get() = tasks.count { it.selesai }
}

/**
 * VIEWMODEL layar Daftar Tugas.
 * - Menggabungkan daftar tugas dari Room + preferensi Mode Ringkas dari DataStore
 *   menjadi satu StateFlow<TaskListUiState>.
 * - Menerima EVENT dari UI: ubah status tugas, ubah Mode Ringkas.
 */
class TaskListViewModel(
    private val taskRepository: TaskRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    val uiState: StateFlow<TaskListUiState> =
        combine(
            taskRepository.getAllTasks(),
            userPreferences.modeRingkas
        ) { tasks, modeRingkas ->
            TaskListUiState(tasks = tasks, modeRingkas = modeRingkas, isLoading = false)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TaskListUiState()
        )

    // EVENT: checkbox di daftar ditekan
    fun toggleSelesai(task: Task) {
        viewModelScope.launch {
            taskRepository.updateStatus(task.id, !task.selesai)
        }
    }

    // EVENT: switch Mode Tampilan Ringkas diubah
    fun setModeRingkas(aktif: Boolean) {
        viewModelScope.launch {
            userPreferences.setModeRingkas(aktif)
        }
    }
}
