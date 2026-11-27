package com.zikrul.tugasku.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

// Membuat satu DataStore bernama "user_preferences" untuk seluruh aplikasi
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

/**
 * PREFERENCES DATASTORE: menyimpan pengaturan kecil berbentuk key-value.
 * Dipakai HANYA untuk preferensi "Mode tampilan ringkas" (ON/OFF).
 * Nilainya tetap tersimpan setelah aplikasi ditutup dan dibuka kembali.
 */
class UserPreferences(private val context: Context) {

    private companion object {
        val MODE_RINGKAS = booleanPreferencesKey("mode_ringkas")
    }

    // Membaca nilai. Default = false (mode normal) jika belum pernah diatur.
    val modeRingkas: Flow<Boolean> = context.dataStore.data
        .catch { error ->
            // Jika file preferensi gagal dibaca, pakai nilai kosong agar tidak crash
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { preferences -> preferences[MODE_RINGKAS] ?: false }

    // Menyimpan nilai baru
    suspend fun setModeRingkas(aktif: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[MODE_RINGKAS] = aktif
        }
    }
}
