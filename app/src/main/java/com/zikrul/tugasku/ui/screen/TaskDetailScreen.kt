package com.zikrul.tugasku.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zikrul.tugasku.data.local.Task
import com.zikrul.tugasku.ui.components.StatusChip
import com.zikrul.tugasku.ui.viewmodel.AppViewModelProvider
import com.zikrul.tugasku.ui.viewmodel.TaskDetailViewModel
import kotlinx.coroutines.launch

/**
 * LAYAR 2: DETAIL TUGAS
 * - Menampilkan semua informasi satu tugas.
 * - Tombol ubah status, tombol Edit (ke Form), dan tombol Hapus (dengan konfirmasi).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailScreen(
    onNavigateBack: () -> Unit,
    onEditClick: (Long) -> Unit,
    viewModel: TaskDetailViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()
    var tampilkanDialogHapus by remember { mutableStateOf(false) }
    val task = uiState.task

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Tugas") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    if (task != null) {
                        IconButton(onClick = { onEditClick(task.id) }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Ubah tugas")
                        }
                        IconButton(onClick = { tampilkanDialogHapus = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Hapus tugas")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }
            }

            task == null -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) { Text("Tugas tidak ditemukan.") }
            }

            else -> {
                DetailContent(
                    task = task,
                    onToggleSelesai = { viewModel.toggleSelesai() },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }

    // Dialog konfirmasi sebelum menghapus
    if (tampilkanDialogHapus && task != null) {
        AlertDialog(
            onDismissRequest = { tampilkanDialogHapus = false },
            title = { Text("Hapus tugas?") },
            text = { Text("Tugas \"${task.namaTugas}\" akan dihapus permanen.") },
            confirmButton = {
                TextButton(onClick = {
                    tampilkanDialogHapus = false
                    coroutineScope.launch {
                        viewModel.deleteTask()   // DELETE di Room
                        onNavigateBack()         // lalu kembali ke Daftar
                    }
                }) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { tampilkanDialogHapus = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun DetailContent(
    task: Task,
    onToggleSelesai: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = task.namaTugas,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )
            StatusChip(task = task)
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InfoRow(label = "Mata Kuliah", value = task.mataKuliah)
                InfoRow(label = "Catatan", value = task.catatan)
            }
        }

        Spacer(Modifier.height(4.dp))

        // Tombol ubah status (UPDATE status)
        if (task.selesai) {
            OutlinedButton(onClick = onToggleSelesai, modifier = Modifier.fillMaxWidth()) {
                Text("Tandai Belum Selesai")
            }
        } else {
            Button(onClick = onToggleSelesai, modifier = Modifier.fillMaxWidth()) {
                Text("Tandai Selesai")
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value.ifBlank { "-" },
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
