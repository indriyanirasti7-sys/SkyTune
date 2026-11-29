package com.rasti.skytune.ui.screens.login

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.rasti.skytune.R
import com.rasti.skytune.auth.AuthRepository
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
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    authRepository: AuthRepository,
    onLoginSuccess: () -> Unit = {},
    onNavigateToRegister: () -> Unit = {},
    /** Called after Google sign-in when the user needs to set a username. */
    onNeedsUsername: () -> Unit = {},
    darkTheme: Boolean = isSystemInDarkTheme(),
) {
    var email     by remember { mutableStateOf("") }
    var password  by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val focusManager = LocalFocusManager.current
    val scope        = rememberCoroutineScope()

    fun submitEmailLogin() {
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty()) { errorMessage = "Email is required."; return }
        if (password.length < 8)  { errorMessage = "Password must be at least 8 characters."; return }
        errorMessage = null
        isLoading    = true
        focusManager.clearFocus()
        scope.launch {
            val result = authRepository.signInWithEmail(cleanEmail, password)
            isLoading  = false
            result.fold(
                onSuccess = { onLoginSuccess() },
                onFailure = { errorMessage = it.message ?: "Sign in failed. Please try again." },
            )
        }
    }

    // ── Google Sign-In ────────────────────────────────────────────────────────
    // Currently a stub. To wire the real flow, see GOOGLE_SIGNIN_SETUP.md.
    // Replace launchGoogleSignIn() body with the actual Google credential flow.
    fun launchGoogleSignIn() {
        if (isLoading) return
        errorMessage = null
        isLoading    = true
        scope.launch {
            // STUB — replace with real Google Sign-In intent result.
            // See GOOGLE_SIGNIN_SETUP.md for step-by-step instructions.
            val result = authRepository.signInWithGoogle(
                idToken     = "stub_token",
                displayName = "Google User",
                email       = "user@gmail.com",
                photoUrl    = null,
            )
            isLoading = false
            result.fold(
                onSuccess = {
                    if (authRepository.needsUsernameSetup()) onNeedsUsername()
                    else onLoginSuccess()
                },
                onFailure = { errorMessage = it.message ?: "Google sign-in failed." },
            )
        }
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
            // ── Mascot + title ──────────────────────────────────────────────
            PixelMascotCat(cell = 4.dp)

            Spacer(Modifier.height(14.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(text = "SKYTUNE", style = PixelType.headL, color = p.ink)
                PixelTag(
                    text = stringResource(R.string.login_tag),
                    color = PixelColors.Yellow,
                    contentColor = PixelColors.Ink,
                    rotation = -3f,
                )
            }

            Spacer(Modifier.height(6.dp))

            Text(
                text  = stringResource(R.string.login_tagline),
                style = PixelType.bodySm,
                color = p.muted,
            )

            Spacer(Modifier.height(24.dp))

            // ── Main card ───────────────────────────────────────────────────
            PixelCard(color = p.card, modifier = Modifier.fillMaxWidth()) {

                Text(
                    text  = stringResource(R.string.login_title),
                    style = PixelType.head,
                    color = p.ink,
                )

                Spacer(Modifier.height(16.dp))

                // ── Google button (primary CTA) ─────────────────────────────
                GoogleSignInButton(
                    isLoading = isLoading,
                    onClick   = ::launchGoogleSignIn,
                )

                // ── OR divider ──────────────────────────────────────────────
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(Modifier.weight(1f).height(2.dp).background(p.outline.copy(alpha = 0.25f)))
                    Text(
                        text  = stringResource(R.string.login_or),
                        style = PixelType.labelSm,
                        color = p.muted,
                    )
                    Box(Modifier.weight(1f).height(2.dp).background(p.outline.copy(alpha = 0.25f)))
                }
                Spacer(Modifier.height(16.dp))

                // ── Email ───────────────────────────────────────────────────
                LoginFieldBox(
                    value        = email,
                    onValueChange = {
                        email = it
                        if (errorMessage != null) errorMessage = null
                    },
                    placeholder  = stringResource(R.string.login_hint_email),
                    imeAction    = ImeAction.Next,
                    keyboardType = KeyboardType.Email,
                    modifier     = Modifier.fillMaxWidth(),
                )

                Spacer(Modifier.height(12.dp))

                // ── Password ────────────────────────────────────────────────
                LoginFieldBox(
                    value        = password,
                    onValueChange = {
                        password = it
                        if (errorMessage != null) errorMessage = null
                    },
                    placeholder  = stringResource(R.string.login_hint_password),
                    isPassword   = true,
                    imeAction    = ImeAction.Done,
                    keyboardType = KeyboardType.Password,
                    onImeAction  = ::submitEmailLogin,
                    modifier     = Modifier.fillMaxWidth(),
                )

                // ── Error banner ────────────────────────────────────────────
                if (errorMessage != null) {
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(PixelColors.PeachSoft)
                            .border(2.dp, PixelColors.PeachInk.copy(alpha = 0.4f))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text  = errorMessage!!,
                            style = PixelType.bodySm,
                            color = PixelColors.PeachInk,
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                // ── Sign in button ──────────────────────────────────────────
                PixelButton(
                    onClick  = ::submitEmailLogin,
                    color    = PixelColors.Peach,
                    enabled  = !isLoading,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier    = Modifier.size(16.dp),
                            color       = PixelColors.Ink,
                            strokeWidth = 2.dp,
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        text  = if (isLoading) stringResource(R.string.login_loading)
                                else stringResource(R.string.login_btn_signin),
                        style = PixelType.label,
                        color = PixelColors.Ink,
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // ── Create account ──────────────────────────────────────────────
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    text  = stringResource(R.string.login_no_account),
                    style = PixelType.bodySm,
                    color = p.muted,
                )
                Text(
                    text  = stringResource(R.string.login_create_account),
                    style = PixelType.bodySm.copy(fontWeight = FontWeight.Bold),
                    color = if (p.dark) PixelColors.Yellow else PixelColors.Blue,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable(
                        role    = Role.Button,
                        onClick = onNavigateToRegister,
                    ),
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Google button — neo-brutalist with pressed effect
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun GoogleSignInButton(isLoading: Boolean, onClick: () -> Unit) {
    val p      = LocalPixelPalette.current
    val shape  = remember { SteppedShape(3.dp) }
    val src    = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val depth  = 3.dp
    val shift  = if (pressed && !isLoading) depth else 0.dp

    Box(Modifier.fillMaxWidth().padding(end = depth, bottom = depth)) {
        Row(
            modifier = Modifier
                .offset(x = shift, y = shift)
                .fillMaxWidth()
                .pixelShadow(p.shadow, shape, depth - shift)
                .background(Color.White, shape)
                .border(2.dp, p.outline, shape)
                .clip(shape)
                .clickable(
                    interactionSource = src,
                    indication        = null,
                    enabled           = !isLoading,
                    role              = Role.Button,
                    onClick           = onClick,
                )
                .heightIn(min = 52.dp)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment     = Alignment.CenterVertically,
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier    = Modifier.size(18.dp),
                    color       = PixelColors.Ink,
                    strokeWidth = 2.dp,
                )
                Spacer(Modifier.width(10.dp))
            } else {
                // Pixel "G" badge in Google blue
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(Color(0xFF4285F4), SteppedShape(2.dp))
                        .border(1.dp, PixelColors.Ink, SteppedShape(2.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text  = "G",
                        style = PixelType.label.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                    )
                }
                Spacer(Modifier.width(10.dp))
            }
            Text(
                text  = stringResource(R.string.login_btn_google),
                style = PixelType.label,
                color = PixelColors.Ink,
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Reusable text field
// ─────────────────────────────────────────────────────────────────────────────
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
    val p     = LocalPixelPalette.current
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
            Text(text = placeholder, style = PixelType.bodySm, color = p.muted)
        }
        BasicTextField(
            value                = value,
            onValueChange        = onValueChange,
            singleLine           = true,
            visualTransformation = if (isPassword) PasswordVisualTransformation()
                                   else VisualTransformation.None,
            keyboardOptions      = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction    = imeAction,
            ),
            keyboardActions = KeyboardActions(
                onNext = { onImeAction() },
                onDone = { onImeAction() },
            ),
            textStyle   = PixelType.body.copy(color = p.ink),
            cursorBrush = SolidColor(p.ink),
            modifier    = Modifier.fillMaxWidth(),
        )
    }
}
