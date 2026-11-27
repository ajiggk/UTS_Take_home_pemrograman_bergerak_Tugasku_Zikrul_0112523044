package com.zikrul.tugasku.ui.screen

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zikrul.tugasku.data.local.Task
import com.zikrul.tugasku.ui.components.StatusChip
import com.zikrul.tugasku.ui.viewmodel.AppViewModelProvider
import com.zikrul.tugasku.ui.viewmodel.TaskListViewModel

/**
 * LAYAR 1: DAFTAR TUGAS
 * - Menampilkan semua tugas dengan LazyColumn.
 * - Tombol Tambah (FAB) membuka Form.
 * - Ikon pengaturan berisi switch Mode Tampilan Ringkas (DataStore).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(
    onTaskClick: (Long) -> Unit,
    onAddClick: () -> Unit,
    viewModel: TaskListViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    // Compose MENGAMATI StateFlow; layar otomatis digambar ulang saat state berubah
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var menuTerbuka by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("TugasKu") },
                actions = {
                    Box {
                        IconButton(onClick = { menuTerbuka = true }) {
                            Icon(Icons.Filled.Settings, contentDescription = "Pengaturan")
                        }
                        DropdownMenu(
                            expanded = menuTerbuka,
                            onDismissRequest = { menuTerbuka = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Mode tampilan ringkas") },
                                onClick = { viewModel.setModeRingkas(!uiState.modeRingkas) },
                                trailingIcon = {
                                    Switch(
                                        checked = uiState.modeRingkas,
                                        onCheckedChange = { viewModel.setModeRingkas(it) }
                                    )
                                }
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClick,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Tambah") }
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

            // KONDISI KOSONG: pesan saat belum ada tugas
            uiState.tasks.isEmpty() -> {
                EmptyState(modifier = Modifier.padding(innerPadding))
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(if (uiState.modeRingkas) 6.dp else 10.dp)
                ) {
                    item {
                        Text(
                            text = "${uiState.jumlahSelesai} dari ${uiState.tasks.size} tugas selesai",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                    items(items = uiState.tasks, key = { it.id }) { task ->
                        TaskItem(
                            task = task,
                            modeRingkas = uiState.modeRingkas,
                            onClick = { onTaskClick(task.id) },
                            onToggleSelesai = { viewModel.toggleSelesai(task) }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Satu kartu tugas di daftar. Ada dua tampilan:
 * - Mode ringkas ON : satu baris (nama + status)
 * - Mode ringkas OFF: nama, mata kuliah, potongan catatan, dan status
 */
@Composable
private fun TaskItem(
    task: Task,
    modeRingkas: Boolean,
    onClick: () -> Unit,
    onToggleSelesai: () -> Unit
) {
    val gayaNama = if (task.selesai) TextDecoration.LineThrough else TextDecoration.None

    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        if (modeRingkas) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(checked = task.selesai, onCheckedChange = { onToggleSelesai() })
                Text(
                    text = task.namaTugas,
                    style = MaterialTheme.typography.bodyLarge,
                    textDecoration = gayaNama,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                StatusChip(task = task)
            }
        } else {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Checkbox(checked = task.selesai, onCheckedChange = { onToggleSelesai() })
                Column(
                    modifier = Modifier.weight(1f).padding(top = 10.dp, start = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = task.namaTugas,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = gayaNama
                    )
                    if (task.mataKuliah.isNotBlank()) {
                        Text(
                            text = task.mataKuliah,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (task.catatan.isNotBlank()) {
                        Text(
                            text = task.catatan,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    StatusChip(task = task)
                }
            }
        }
    }
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Belum ada tugas",
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Tekan tombol Tambah untuk mencatat tugas kuliah pertamamu.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
