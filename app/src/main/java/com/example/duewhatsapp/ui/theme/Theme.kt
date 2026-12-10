package com.example.duewhatsapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class AppThemeMode(val key: String, val label: String) {
    AUTO("auto", "System default (recommended)"),
    GREEN("green", "Green"),
    BLUE("blue", "Blue"),
    DARK("dark", "Dark"),
    CONTRAST("contrast", "High contrast");

    companion object {
        fun fromKey(key: String?): AppThemeMode = entries.firstOrNull { it.key == key } ?: AUTO
    }
}

private fun green() = lightColorScheme(
    primary = Color(0xFF1F8F6A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD8F3E8),
    onPrimaryContainer = Color(0xFF0F4D38),
    secondary = Color(0xFF2F6FDB),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE3ECFF),
    onSecondaryContainer = Color(0xFF163A78),
    tertiary = Color(0xFFE59A2E),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFF2D9),
    onTertiaryContainer = Color(0xFF6A4300),
    background = Color(0xFFF6FAF8),
    onBackground = Color(0xFF182321),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF182321),
    surfaceVariant = Color(0xFFEAF1EE),
    onSurfaceVariant = Color(0xFF455552),
    outline = Color(0xFF9FB2AA),
    error = Color(0xFFD9534F),
    onError = Color.White,
)

private fun blue() = lightColorScheme(
    primary = Color(0xFF2F6FDB),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE9FF),
    onPrimaryContainer = Color(0xFF123A75),
    secondary = Color(0xFF1F8F6A),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDDF5EC),
    onSecondaryContainer = Color(0xFF0F4D38),
    tertiary = Color(0xFFE59A2E),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFF2D9),
    onTertiaryContainer = Color(0xFF6A4300),
    background = Color(0xFFF5F8FC),
    onBackground = Color(0xFF18212B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF18212B),
    surfaceVariant = Color(0xFFEAF0F7),
    onSurfaceVariant = Color(0xFF465466),
    outline = Color(0xFFA7B7CA),
    error = Color(0xFFD9534F),
    onError = Color.White,
)

private fun contrast() = lightColorScheme(
    primary = Color(0xFF0B6A4D),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCFEFE2),
    onPrimaryContainer = Color(0xFF063A2A),
    secondary = Color(0xFF0F5FCC),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD6E7FF),
    onSecondaryContainer = Color(0xFF082E66),
    tertiary = Color(0xFFB86A00),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE6BF),
    onTertiaryContainer = Color(0xFF5A3300),
    background = Color(0xFFF7FAF8),
    onBackground = Color(0xFF101817),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF101817),
    surfaceVariant = Color(0xFFE6EEEA),
    onSurfaceVariant = Color(0xFF2F3E3A),
    outline = Color(0xFF7E948C),
    error = Color(0xFFC93D39),
    onError = Color.White,
)

private fun dark() = darkColorScheme(
    primary = Color(0xFF5FD6B0),
    onPrimary = Color(0xFF00382A),
    primaryContainer = Color(0xFF145243),
    onPrimaryContainer = Color(0xFFCFFAE9),
    secondary = Color(0xFF8AB4FF),
    onSecondary = Color(0xFF082E66),
    secondaryContainer = Color(0xFF27406B),
    onSecondaryContainer = Color(0xFFDCE9FF),
    tertiary = Color(0xFFF2C36B),
    onTertiary = Color(0xFF3D2A00),
    tertiaryContainer = Color(0xFF5A430F),
    onTertiaryContainer = Color(0xFFFFE7B8),
    background = Color(0xFF0F1514),
    onBackground = Color(0xFFE4ECE9),
    surface = Color(0xFF151D1B),
    onSurface = Color(0xFFE4ECE9),
    surfaceVariant = Color(0xFF24302D),
    onSurfaceVariant = Color(0xFFB9C8C2),
    outline = Color(0xFF6F827B),
    error = Color(0xFFFF8A84),
    onError = Color(0xFF5A1110),
)

@Composable
fun DueWhatsAppTheme(
    themeMode: AppThemeMode = AppThemeMode.AUTO,
    darkTheme: Boolean = false, // kept for compatibility
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val colors = when (themeMode) {
        AppThemeMode.AUTO -> if (systemDark) dark() else green()
        AppThemeMode.GREEN -> green()
        AppThemeMode.BLUE -> blue()
        AppThemeMode.CONTRAST -> contrast()
        AppThemeMode.DARK -> dark()
    }
    MaterialTheme(
        colorScheme = colors,
        typography = androidx.compose.material3.Typography(),
        content = content
    )
}
