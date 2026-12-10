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

private val BrandEmerald = Color(0xFF087F5B)
private val BrandMint = Color(0xFF42D6A4)
private val BrandDarkBg = Color(0xFF101B18)
private val BrandLightBg = Color(0xFFF5FAF7)
private val BrandPrimaryText = Color(0xFF17231F)
private val BrandSecondaryText = Color(0xFF728078)
private val BrandSuccess = Color(0xFF16865D)
private val BrandWarning = Color(0xFFE59A32)
private val BrandError = Color(0xFFD94848)

private fun green() = lightColorScheme(
    primary = BrandEmerald,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD8EFE7),
    onPrimaryContainer = Color(0xFF063F2E),
    secondary = BrandMint,
    onSecondary = Color(0xFF06382A),
    secondaryContainer = Color(0xFFDDF7EE),
    onSecondaryContainer = Color(0xFF0A4A39),
    tertiary = BrandWarning,
    onTertiary = Color(0xFF2F2000),
    tertiaryContainer = Color(0xFFFFF0D6),
    onTertiaryContainer = Color(0xFF5A3A00),
    background = BrandLightBg,
    onBackground = BrandPrimaryText,
    surface = Color(0xFFFFFFFF),
    onSurface = BrandPrimaryText,
    surfaceVariant = Color(0xFFE8EFEC),
    onSurfaceVariant = BrandSecondaryText,
    outline = Color(0xFFB7C7C1),
    error = BrandError,
    onError = Color.White,
)

private fun blue() = lightColorScheme(
    primary = Color(0xFF2F6FDB),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE9FF),
    onPrimaryContainer = Color(0xFF123A75),
    secondary = BrandEmerald,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD8EFE7),
    onSecondaryContainer = Color(0xFF063F2E),
    tertiary = BrandWarning,
    onTertiary = Color(0xFF2F2000),
    tertiaryContainer = Color(0xFFFFF0D6),
    onTertiaryContainer = Color(0xFF5A3A00),
    background = Color(0xFFF5F8FC),
    onBackground = Color(0xFF18212B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF18212B),
    surfaceVariant = Color(0xFFEAF0F7),
    onSurfaceVariant = Color(0xFF526173),
    outline = Color(0xFFAFC0D4),
    error = BrandError,
    onError = Color.White,
)

private fun contrast() = lightColorScheme(
    primary = Color(0xFF065F46),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCFEFE2),
    onPrimaryContainer = Color(0xFF042F23),
    secondary = Color(0xFF0F5FCC),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD6E7FF),
    onSecondaryContainer = Color(0xFF082E66),
    tertiary = Color(0xFFB86A00),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE6BF),
    onTertiaryContainer = Color(0xFF4A2A00),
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
    primary = BrandMint,
    onPrimary = Color(0xFF00382A),
    primaryContainer = Color(0xFF114B3C),
    onPrimaryContainer = Color(0xFFD5F7EC),
    secondary = Color(0xFF8ADBC3),
    onSecondary = Color(0xFF00382A),
    secondaryContainer = Color(0xFF1D3A33),
    onSecondaryContainer = Color(0xFFD5F7EC),
    tertiary = Color(0xFFF2C36B),
    onTertiary = Color(0xFF3D2A00),
    tertiaryContainer = Color(0xFF5A430F),
    onTertiaryContainer = Color(0xFFFFE7B8),
    background = BrandDarkBg,
    onBackground = Color(0xFFE4ECE9),
    surface = Color(0xFF172321),
    onSurface = Color(0xFFE4ECE9),
    surfaceVariant = Color(0xFF22302D),
    onSurfaceVariant = Color(0xFFB8C8C2),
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
