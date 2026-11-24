package com.rasti.skytune.ui.screens.login

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.rasti.skytune.ui.components.LocalPixelPalette
import com.rasti.skytune.ui.components.PixelButton
import com.rasti.skytune.ui.components.PixelCard
import com.rasti.skytune.ui.components.PixelColors
import com.rasti.skytune.ui.components.PixelMascotCat
import com.rasti.skytune.ui.components.PixelTag
import com.rasti.skytune.ui.components.PixelThemeProvider
import com.rasti.skytune.ui.components.PixelType
import com.rasti.skytune.ui.components.SteppedShape
import com.rasti.skytune.ui.components.pixelShadow

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit = {},
    onNavigateToRegister: () -> Unit = {},
    darkTheme: Boolean = isSystemInDarkTheme(),
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val focusManager = LocalFocusManager.current

    fun submitLogin() {
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty() || password.length < 8) {
            errorMessage = "Email tidak boleh kosong & password min. 8 karakter"
            return
        }
        errorMessage = null
        isLoading = true
        focusManager.clearFocus()
        onLoginSuccess()
    }

    PixelThemeProvider(darkTheme = darkTheme) {
        val p = LocalPixelPalette.current

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(p.bg)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            PixelMascotCat(cell = 4.dp)

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "SKYTUNE",
                    style = PixelType.headL,
                    color = p.ink,
                )
                PixelTag(
                    text = "LOGIN",
                    color = PixelColors.Yellow,
                    contentColor = PixelColors.Ink,
                    rotation = -3f,
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Kirim lagu, muncul di layar temanmu",
                style = PixelType.bodySm,
                color = p.muted,
            )

            Spacer(modifier = Modifier.height(24.dp))

            PixelCard(
                color = p.card,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Masuk ke Akun",
                    style = PixelType.head,
                    color = p.ink,
                )

                Spacer(modifier = Modifier.height(16.dp))

                LoginFieldBox(
                    value = email,
                    onValueChange = {
                        email = it
                        if (errorMessage != null) errorMessage = null
                    },
                    placeholder = "Email",
                    imeAction = ImeAction.Next,
                    keyboardType = KeyboardType.Email,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(14.dp))

                LoginFieldBox(
                    value = password,
                    onValueChange = {
                        password = it
                        if (errorMessage != null) errorMessage = null
                    },
                    placeholder = "Password (min. 8 karakter)",
                    isPassword = true,
                    imeAction = ImeAction.Done,
                    keyboardType = KeyboardType.Password,
                    onImeAction = { submitLogin() },
                    modifier = Modifier.fillMaxWidth(),
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(PixelColors.PeachSoft)
                            .border(2.dp, p.outline)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = errorMessage!!,
                            style = PixelType.bodySm,
                            color = PixelColors.PeachInk,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                PixelButton(
                    onClick = { submitLogin() },
                    color = PixelColors.Peach,
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = if (isLoading) "MEMUAT..." else "MASUK",
                        style = PixelType.label,
                        color = PixelColors.Ink,
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                PixelButton(
                    onClick = {
                        if (!isLoading) {
                            errorMessage = null
                            isLoading = true
                            onLoginSuccess()
                        }
                    },
                    color = p.cardAlt,
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "MASUK DENGAN GOOGLE",
                        style = PixelType.label,
                        color = p.ink,
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "Belum punya akun? ",
                    style = PixelType.bodySm,
                    color = p.muted,
                )
                Text(
                    text = "Buat akun",
                    style = PixelType.bodySm.copy(fontWeight = FontWeight.Bold),
                    color = if (p.dark) PixelColors.Yellow else PixelColors.Blue,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable(onClick = onNavigateToRegister),
                )
            }
        }
    }
}

@Composable
private fun LoginFieldBox(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    imeAction: ImeAction = ImeAction.Default,
    keyboardType: KeyboardType = KeyboardType.Text,
    onImeAction: () -> Unit = {},
) {
    val p = LocalPixelPalette.current
    val shape = remember { SteppedShape(3.dp) }

    Box(
        modifier = modifier
            .padding(end = 2.dp, bottom = 2.dp)
            .pixelShadow(p.shadow, shape, 2.dp)
            .background(p.cardAlt, shape)
            .border(2.dp, p.outline, shape)
            .heightIn(min = 48.dp)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (value.isEmpty()) {
            Text(
                text = placeholder,
                style = PixelType.bodySm,
                color = p.muted,
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            visualTransformation = if (isPassword) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = imeAction,
            ),
            keyboardActions = KeyboardActions(
                onNext = { onImeAction() },
                onDone = { onImeAction() },
            ),
            textStyle = PixelType.body.copy(color = p.ink),
            cursorBrush = SolidColor(p.ink),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}