package com.zikrul.tugasku

import android.app.Application
import com.zikrul.tugasku.data.local.TaskDatabase
import com.zikrul.tugasku.data.preferences.UserPreferences
import com.zikrul.tugasku.data.repository.TaskRepository

/**
 * Kelas Application dibuat SATU kali saat aplikasi dibuka.
 * Di sini  menyiapkan objek yang dipakai bersama oleh semua layar:
 * Database Room, Repository, dan DataStore.
 *
 * `by lazy` artinya objek baru dibuat saat pertama kali dipakai.
 * Didaftarkan di AndroidManifest.xml lewat android:name=".TugasKuApplication".
 */
class TugasKuApplication : Application() {

    val database: TaskDatabase by lazy { TaskDatabase.getDatabase(this) }

    val taskRepository: TaskRepository by lazy { TaskRepository(database.taskDao()) }

    val userPreferences: UserPreferences by lazy { UserPreferences(this) }
}
