package com.agon.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

enum class ThemeMode {
    SYSTEM, DARK, LIGHT
}

private val DarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = Color.White,
    primaryContainer = DarkBlueAccent,
    onPrimaryContainer = Color.White,
    secondary = SoftCyan,
    onSecondary = Color(0xFF0B0F17),
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkGlassSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkGlassSurfaceElevated,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkGlassBorder,
    outlineVariant = Color(0x20FFFFFF)
)

private val LightColorScheme = lightColorScheme(
    primary = ElectricBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD0E1FF),
    onPrimaryContainer = Color(0xFF001A41),
    secondary = SoftCyan,
    onSecondary = Color(0xFF00363F),
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightGlassSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightGlassSurfaceElevated,
    onSurfaceVariant = LightTextSecondary,
    outline = LightGlassBorder,
    outlineVariant = Color(0x30CBD5E1)
)

@Composable
fun AgonAppTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content,
    )
}
