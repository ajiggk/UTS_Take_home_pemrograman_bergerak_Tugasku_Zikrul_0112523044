package com.zikrul.tugasku.data.repository

import com.zikrul.tugasku.data.local.Task
import com.zikrul.tugasku.data.local.TaskDao
import kotlinx.coroutines.flow.Flow

/**
 * REPOSITORY: perantara antara ViewModel dan sumber data (Room).
 * ViewModel tidak memanggil DAO secara langsung, melainkan lewat Repository.
 * Keuntungannya: jika sumber data berubah, ViewModel tidak perlu diubah.
 */
class TaskRepository(private val taskDao: TaskDao) {

    fun getAllTasks(): Flow<List<Task>> = taskDao.getAllTasks()

    fun getTaskById(id: Long): Flow<Task?> = taskDao.getTaskById(id)

    suspend fun insertTask(task: Task): Long = taskDao.insert(task)

    suspend fun updateTask(task: Task) = taskDao.update(task)

    suspend fun updateStatus(id: Long, selesai: Boolean) = taskDao.updateStatus(id, selesai)

    suspend fun deleteTask(task: Task) = taskDao.delete(task)
}
