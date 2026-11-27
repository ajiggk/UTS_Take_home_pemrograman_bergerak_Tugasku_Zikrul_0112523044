package com.zikrul.tugasku.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * DAO (Data Access Object): daftar perintah untuk membaca dan mengubah tabel "tasks".
 * Room membuat isi fungsi-fungsi ini secara otomatis saat build (lewat KSP).
 *
 * - Fungsi yang mengembalikan Flow akan otomatis mengirim data baru setiap tabel berubah.
 * - Fungsi `suspend` dijalankan di background (coroutine) agar UI tidak macet.
 */
@Dao
interface TaskDao {

    // READ: semua tugas. Yang belum selesai di atas, lalu yang terbaru di atas.
    @Query("SELECT * FROM tasks ORDER BY selesai ASC, id DESC")
    fun getAllTasks(): Flow<List<Task>>

    // READ: satu tugas berdasarkan id (untuk layar Detail dan Form Ubah)
    @Query("SELECT * FROM tasks WHERE id = :id")
    fun getTaskById(id: Long): Flow<Task?>

    // CREATE
    @Insert
    suspend fun insert(task: Task): Long

    // UPDATE seluruh data tugas
    @Update
    suspend fun update(task: Task)

    // UPDATE status saja (Selesai / Belum selesai)
    @Query("UPDATE tasks SET selesai = :selesai WHERE id = :id")
    suspend fun updateStatus(id: Long, selesai: Boolean)

    // DELETE
    @Delete
    suspend fun delete(task: Task)
}
