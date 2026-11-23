package com.rasti.skytune.ui.screens.login

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rasti.skytune.ui.components.MascotWithHeadphone // <-- Import maskot baru
import com.rasti.skytune.ui.components.PixelButton
import com.rasti.skytune.ui.components.PixelCard
import com.rasti.skytune.ui.components.PixelTextField
import com.rasti.skytune.ui.theme.*

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit = {},
    onNavigateToRegister: () -> Unit = {}
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        // --- MASKOT SECTION (Sudah diganti ke yang baru) ---
        MascotWithHeadphone(modifier = Modifier.fillMaxWidth())

        // Judul Aplikasi
        Text(
            text = "SkyTune",
            fontSize = 48.sp,
            fontWeight = FontWeight.Black,
            color = InkText
        )
        Text(
            text = "Kirim lagu, muncul di layar temanmu",
            fontSize = 14.sp,
            color = InkText.copy(alpha = 0.7f),
            modifier = Modifier.padding(top = 8.dp, bottom = 32.dp)
        )

        // Kartu Form Login
        PixelCard(
            backgroundColor = Color.White,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Masuk ke Akun",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = InkText,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Input Email
            PixelTextField(
                value = email,
                onValueChange = { email = it },
                placeholder = "Email",
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Input Password
            PixelTextField(
                value = password,
                onValueChange = { password = it },
                placeholder = "Password (min. 8 karakter)",
                modifier = Modifier.fillMaxWidth()
            )

            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Tombol Masuk
            PixelButton(
                text = if (isLoading) "Memuat..." else "Masuk",
                backgroundColor = Peach,
                textColor = InkText,
                onClick = {
                    if (email.isEmpty() || password.length < 8) {
                        errorMessage = "Email tidak boleh kosong & password min. 8 karakter"
                    } else {
                        errorMessage = null
                        isLoading = true
                        onLoginSuccess()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Tombol Google
            PixelButton(
                text = "Masuk dengan Google",
                backgroundColor = Color.White,
                textColor = InkText,
                onClick = { onLoginSuccess() },
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Link ke Daftar
        Row {
            Text(text = "Belum punya akun? ", color = InkText)
            Text(
                text = "Buat akun",
                color = SecondaryBlue,
                fontWeight = FontWeight.Bold,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier.clickable { onNavigateToRegister() }
            )
        }
    }
}