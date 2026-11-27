package com.zikrul.tugasku.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zikrul.tugasku.data.local.Task
import com.zikrul.tugasku.data.repository.TaskRepository
import com.zikrul.tugasku.ui.navigation.TugasKuRoutes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * UI STATE layar Form Tambah/Ubah Tugas.
 * namaError berisi pesan validasi; null artinya tidak ada error.
 */
data class TaskFormUiState(
    val namaTugas: String = "",
    val mataKuliah: String = "",
    val catatan: String = "",
    val selesai: Boolean = false,
    val namaError: String? = null,
    val isEditMode: Boolean = false,
    val isLoading: Boolean = false
)

/**
 * VIEWMODEL layar Form.
 * - taskId = -1 → mode TAMBAH (Create)
 * - taskId > 0  → mode UBAH (Update), data lama dimuat dari Room
 */
class TaskFormViewModel(
    savedStateHandle: SavedStateHandle,
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val taskId: Long =
        savedStateHandle.get<Long>(TugasKuRoutes.ARG_TASK_ID) ?: TugasKuRoutes.NO_TASK_ID

    private val isEditMode: Boolean = taskId != TugasKuRoutes.NO_TASK_ID

    // MutableStateFlow hanya bisa diubah dari dalam ViewModel
    private val _uiState = MutableStateFlow(
        TaskFormUiState(isEditMode = isEditMode, isLoading = isEditMode)
    )
    // UI hanya bisa membaca (StateFlow, bukan Mutable)
    val uiState: StateFlow<TaskFormUiState> = _uiState.asStateFlow()

    init {
        if (isEditMode) {
            viewModelScope.launch {
                val task = taskRepository.getTaskById(taskId).first()
                _uiState.update { state ->
                    if (task == null) {
                        state.copy(isLoading = false)
                    } else {
                        state.copy(
                            namaTugas = task.namaTugas,
                            mataKuliah = task.mataKuliah,
                            catatan = task.catatan,
                            selesai = task.selesai,
                            isLoading = false
                        )
                    }
                }
            }
        }
    }

    // EVENT: pengguna mengetik di field
    fun onNamaTugasChange(value: String) {
        // Pesan error dihapus saat pengguna mulai mengetik lagi
        _uiState.update { it.copy(namaTugas = value, namaError = null) }
    }

    fun onMataKuliahChange(value: String) {
        _uiState.update { it.copy(mataKuliah = value) }
    }

    fun onCatatanChange(value: String) {
        _uiState.update { it.copy(catatan = value) }
    }

    /**
     * EVENT: tombol Simpan ditekan.
     * VALIDASI: nama tugas tidak boleh kosong (spasi saja juga dianggap kosong).
     * Mengembalikan true jika berhasil disimpan, false jika validasi gagal.
     */
    suspend fun saveTask(): Boolean {
        val state = _uiState.value

        if (state.namaTugas.isBlank()) {
            _uiState.update { it.copy(namaError = "Nama tugas tidak boleh kosong") }
            return false
        }

        val task = Task(
            id = if (isEditMode) taskId else 0,
            namaTugas = state.namaTugas.trim(),
            mataKuliah = state.mataKuliah.trim(),
            catatan = state.catatan.trim(),
            selesai = state.selesai
        )

        if (isEditMode) {
            taskRepository.updateTask(task)   // UPDATE
        } else {
            taskRepository.insertTask(task)   // CREATE
        }
        return true
    }
}
