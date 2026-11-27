package com.zikrul.tugasku.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zikrul.tugasku.data.local.Task
import com.zikrul.tugasku.data.local.statusLabel

/**
 * Label kecil berbentuk kapsul untuk menampilkan status tugas.
 * Warnanya berbeda antara "Selesai" dan "Belum selesai".
 */
@Composable
fun StatusChip(task: Task, modifier: Modifier = Modifier) {
    val containerColor =
        if (task.selesai) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceVariant
    val contentColor =
        if (task.selesai) MaterialTheme.colorScheme.onPrimaryContainer
        else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = containerColor,
        contentColor = contentColor
    ) {
        Text(
            text = task.statusLabel,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
