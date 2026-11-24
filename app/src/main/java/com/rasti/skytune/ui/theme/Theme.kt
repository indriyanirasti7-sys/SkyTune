package com.rasti.skytune.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

val LocalDarkTheme = staticCompositionLocalOf { false }

private val LightColorScheme = lightColorScheme(
    primary = PrimaryCoral,
    onPrimary = CreamBackground,
    secondary = SecondaryBlue,
    onSecondary = CreamBackground,
    tertiary = TertiaryYellow,
    onTertiary = NeutralDark,
    background = CreamBackground,
    onBackground = InkText,
    surface = CardSurfaceLight,
    onSurface = InkText,
    outline = InkText
)

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryCoral,
    onPrimary = DarkBackground,
    secondary = SecondaryBlue,
    onSecondary = DarkBackground,
    tertiary = TertiaryYellow,
    onTertiary = NeutralDark,
    background = DarkBackground,
    onBackground = CreamText,
    surface = CardSurfaceDark,
    onSurface = CreamText,
    outline = CreamText
)

@Composable
fun SkyTuneTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SkyTuneTypography,
            content = content
        )
    }
}
