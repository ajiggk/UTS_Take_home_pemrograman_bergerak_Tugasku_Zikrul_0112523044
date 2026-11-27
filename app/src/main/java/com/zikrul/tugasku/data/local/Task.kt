package com.zikrul.tugasku.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * ENTITY: bentuk satu baris data di tabel "tasks" pada database Room.
 * Field mengikuti ketentuan soal UTS Topik B.
 */
@Entity(tableName = "tasks")
data class Task(
    // Kunci utama, nilainya dibuat otomatis oleh Room (1, 2, 3, ...)
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    // Wajib diisi (divalidasi di TaskFormViewModel)
    val namaTugas: String,
    val mataKuliah: String,
    val catatan: String,
    // false = Belum selesai, true = Selesai
    val selesai: Boolean = false
)

/**
 * Label status yang tampil di layar.
 * Jika dosen meminta mengganti label status, cukup ubah teks di sini.
 */
val Task.statusLabel: String
    get() = if (selesai) "Selesai" else "Belum selesai"
