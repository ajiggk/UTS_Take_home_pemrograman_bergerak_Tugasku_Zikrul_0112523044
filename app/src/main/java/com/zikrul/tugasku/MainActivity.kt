package com.zikrul.tugasku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.zikrul.tugasku.ui.navigation.TugasKuNavHost
import com.zikrul.tugasku.ui.theme.TugasKuTheme

/**
 * Titik masuk aplikasi. Hanya menyiapkan tema Material 3 (TugasKuTheme)
 * lalu menampilkan NavHost yang mengatur ketiga layar.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TugasKuTheme {
                TugasKuNavHost()
            }
        }
    }
}
