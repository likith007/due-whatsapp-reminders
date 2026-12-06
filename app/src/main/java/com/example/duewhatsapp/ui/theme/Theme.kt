package com.example.duewhatsapp.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

enum class ThemeMode { SYSTEM, LIGHT, DARK }

private val LightColors = lightColorScheme(
    primary = Color(0xFF1F7A55),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD8F2E4),
    onPrimaryContainer = Color(0xFF083A27),
    secondary = Color(0xFF4E6A5D),
    secondaryContainer = Color(0xFFDCEBE3),
    background = Color(0xFFF3F7F5),
    onBackground = Color(0xFF16261F),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF16261F),
    surfaceVariant = Color(0xFFE5EEEA),
    onSurfaceVariant = Color(0xFF42544C),
    error = Color(0xFFBA1A1A),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7ED8A8),
    onPrimary = Color(0xFF003822),
    primaryContainer = Color(0xFF1F5A3F),
    onPrimaryContainer = Color(0xFFD7F6E6),
    secondary = Color(0xFFB8D0C3),
    secondaryContainer = Color(0xFF33463E),
    background = Color(0xFF0F1512),
    onBackground = Color(0xFFE3ECE7),
    surface = Color(0xFF171E1A),
    onSurface = Color(0xFFE3ECE7),
    surfaceVariant = Color(0xFF24302B),
    onSurfaceVariant = Color(0xFFC0CEC7),
    error = Color(0xFFFFB4AB),
)

@Composable
fun DueTheme(
    mode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val colors = if (darkTheme) DarkColors else LightColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            window.statusBarColor = colors.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }
    MaterialTheme(
        colorScheme = colors,
        content = content,
    )
}
