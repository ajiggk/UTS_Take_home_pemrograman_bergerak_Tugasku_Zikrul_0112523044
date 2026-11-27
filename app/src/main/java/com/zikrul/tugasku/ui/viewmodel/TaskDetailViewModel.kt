package com.zikrul.tugasku.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zikrul.tugasku.data.local.Task
import com.zikrul.tugasku.data.repository.TaskRepository
import com.zikrul.tugasku.ui.navigation.TugasKuRoutes
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * UI STATE layar Detail Tugas.
 * task = null artinya tugas tidak ditemukan (misalnya sudah dihapus).
 */
data class TaskDetailUiState(
    val task: Task? = null,
    val isLoading: Boolean = true
)

/**
 * VIEWMODEL layar Detail Tugas.
 * Mengambil taskId dari argumen navigasi, lalu mengamati tugas tersebut di Room.
 */
class TaskDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val taskId: Long = checkNotNull(savedStateHandle.get<Long>(TugasKuRoutes.ARG_TASK_ID))

    val uiState: StateFlow<TaskDetailUiState> =
        taskRepository.getTaskById(taskId)
            .map { task -> TaskDetailUiState(task = task, isLoading = false) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = TaskDetailUiState()
            )

    // EVENT: tombol "Tandai Selesai / Belum Selesai"
    fun toggleSelesai() {
        val task = uiState.value.task ?: return
        viewModelScope.launch {
            taskRepository.updateStatus(task.id, !task.selesai)
        }
    }

    // EVENT: hapus tugas. Berupa suspend agar layar baru kembali SETELAH data terhapus.
    suspend fun deleteTask() {
        val task = uiState.value.task ?: return
        taskRepository.deleteTask(task)
    }
}
