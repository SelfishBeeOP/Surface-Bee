package com.agon.app.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// BeeBrowser Apple-Inspired Liquid Glass Palette

// Accent Colors
val ElectricBlue = Color(0xFF4285FF)
val ElectricBlueLight = Color(0xFF66A0FF)
val ElectricBlueGlow = Color(0x4D4285FF)
val SoftCyan = Color(0xFF38C8E8)
val SoftCyanGlow = Color(0x3338C8E8)
val DarkBlueAccent = Color(0xFF1E5BB8)

// Dark Liquid Glass Palette
val DarkBackground = Color(0xFF0B0F17)
val DarkGlassSurface = Color(0xCC151C28)
val DarkGlassSurfaceElevated = Color(0xE61C2635)
val DarkGlassBorder = Color(0x33FFFFFF)
val DarkGlassSpecularHighlight = Color(0x20FFFFFF)
val DarkTextPrimary = Color(0xFFF4F7FC)
val DarkTextSecondary = Color(0xFF9AA8BC)

// Light Liquid Glass Palette
val LightBackground = Color(0xFFF0F4FA)
val LightGlassSurface = Color(0xD9FFFFFF)
val LightGlassSurfaceElevated = Color(0xF2F5F8FE)
val LightGlassBorder = Color(0x40CBD5E1)
val LightGlassSpecularHighlight = Color(0x60FFFFFF)
val LightTextPrimary = Color(0xFF0F172A)
val LightTextSecondary = Color(0xFF475569)

// Status Colors
val Web3Green = Color(0xFF10B981)
val SecureLockGreen = Color(0xFF059669)
val WarningAmber = Color(0xFFF59E0B)
val ErrorRed = Color(0xFFEF4444)

// Helper Glass Gradient Brushes
fun getGlassGradient(isDark: Boolean, opacity: Float = 0.85f): Brush {
    val topColor = if (isDark) Color(0xFF1C2635).copy(alpha = opacity) else Color(0xFFFFFFFF).copy(alpha = opacity)
    val bottomColor = if (isDark) Color(0xFF151C28).copy(alpha = opacity * 0.9f) else Color(0xFFF0F4F8).copy(alpha = opacity * 0.95f)
    return Brush.verticalGradient(listOf(topColor, bottomColor))
}

fun getGlassSpecularBorder(isDark: Boolean): Brush {
    val start = if (isDark) Color(0x40FFFFFF) else Color(0x80FFFFFF)
    val end = if (isDark) Color(0x10FFFFFF) else Color(0x20CBD5E1)
    return Brush.linearGradient(listOf(start, end))
}
