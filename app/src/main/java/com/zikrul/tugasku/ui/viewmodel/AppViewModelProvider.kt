package com.zikrul.tugasku.ui.viewmodel

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.zikrul.tugasku.TugasKuApplication

/**
 * Factory untuk membuat ViewModel beserta "bahan"-nya (Repository dan DataStore).
 * ViewModel tidak bisa dibuat langsung dengan constructor ber-parameter,
 * jadi kita memberi tahu Android cara membuatnya di sini.
 *
 * createSavedStateHandle() berisi argumen navigasi, misalnya taskId.
 */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            TaskListViewModel(
                taskRepository = tugasKuApplication().taskRepository,
                userPreferences = tugasKuApplication().userPreferences
            )
        }
        initializer {
            TaskDetailViewModel(
                savedStateHandle = createSavedStateHandle(),
                taskRepository = tugasKuApplication().taskRepository
            )
        }
        initializer {
            TaskFormViewModel(
                savedStateHandle = createSavedStateHandle(),
                taskRepository = tugasKuApplication().taskRepository
            )
        }
    }
}

// Fungsi bantu untuk mengambil objek TugasKuApplication
fun CreationExtras.tugasKuApplication(): TugasKuApplication =
    (this[APPLICATION_KEY] as TugasKuApplication)
