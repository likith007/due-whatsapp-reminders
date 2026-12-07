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
    primary = Color(0xFF1F7A55),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEFE6),
    onPrimaryContainer = Color(0xFF0C3B2A),
    secondary = Color(0xFF4E6A5D),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE7EFEB),
    onSecondaryContainer = Color(0xFF1E332B),
    background = Color(0xFFF6F8F7),
    onBackground = Color(0xFF18231E),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF18231E),
    surfaceVariant = Color(0xFFEDF2EF),
    onSurfaceVariant = Color(0xFF44544D),
    outline = Color(0xFFC9D5CF),
    error = Color(0xFFBA1A1A),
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
            window.statusBarColor = LightColors.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }
    MaterialTheme(
        colorScheme = LightColors,
        content = content,
    )
}
