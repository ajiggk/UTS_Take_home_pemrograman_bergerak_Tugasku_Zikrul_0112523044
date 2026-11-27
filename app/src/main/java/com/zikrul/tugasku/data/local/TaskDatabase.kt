package com.zikrul.tugasku.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * DATABASE: wadah utama Room. Mendaftarkan Entity (Task) dan menyediakan DAO.
 * Data disimpan di file "tugasku_database" di memori HP, sehingga tidak hilang
 * saat aplikasi ditutup dan dibuka kembali.
 */
@Database(entities = [Task::class], version = 1, exportSchema = false)
abstract class TaskDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao

    companion object {
        // @Volatile: perubahan nilai INSTANCE langsung terlihat oleh semua thread
        @Volatile
        private var INSTANCE: TaskDatabase? = null

        // Pola Singleton: database hanya dibuat satu kali
        fun getDatabase(context: Context): TaskDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    TaskDatabase::class.java,
                    "tugasku_database"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
