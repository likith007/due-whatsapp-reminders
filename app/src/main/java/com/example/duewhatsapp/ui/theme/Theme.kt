package com.example.duewhatsapp.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = Color(0xFF1E8E72),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD9F3EA),
    onPrimaryContainer = Color(0xFF0D3D31),
    secondary = Color(0xFF2F6FDB),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE7F0FF),
    onSecondaryContainer = Color(0xFF123A78),
    background = Color(0xFFF4FAF8),
    onBackground = Color(0xFF172321),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF172321),
    surfaceVariant = Color(0xFFEEF5F2),
    onSurfaceVariant = Color(0xFF4A5C57),
    outline = Color(0xFFCFE0D9),
    error = Color(0xFFCC3D3D),
    tertiaryContainer = Color(0xFFFFF3D6),
    onTertiaryContainer = Color(0xFF5C4300),
)

@Composable
fun DueTheme(
    content: @Composable () -> Unit,
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            window.statusBarColor = Color(0xFF169B76).toArgb()
            window.navigationBarColor = Color(0xFFF7FBFA).toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = true
        }
    }
    MaterialTheme(
        colorScheme = LightColors,
        content = content,
    )
}
