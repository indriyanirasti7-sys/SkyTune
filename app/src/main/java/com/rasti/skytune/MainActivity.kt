package com.rasti.skytune

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.rasti.skytune.di.AppContainer
import com.rasti.skytune.ui.screens.login.LoginScreen
import com.rasti.skytune.ui.screens.search.SearchScreen
import com.rasti.skytune.ui.theme.SkyTuneTheme

class MainActivity : ComponentActivity() {
    // Buat "wadah" untuk semua data/API
    private lateinit var appContainer: AppContainer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        appContainer = AppContainer() // Inisialisasi

        setContent {
            SkyTuneTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var isLoggedIn by remember { mutableStateOf(false) }

                    if (isLoggedIn) {
                        // Tampilkan layar pencarian setelah login
                        SearchScreen(appContainer = appContainer)
                    } else {
                        // Memanggil Layar Login terlebih dahulu
                        LoginScreen(
                            onLoginSuccess = { isLoggedIn = true }
                        )
                    }
                }
            }
        }
    }
}