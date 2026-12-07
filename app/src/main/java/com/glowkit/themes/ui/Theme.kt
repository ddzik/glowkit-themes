package com.glowkit.themes.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val Violet = Color(0xFF7B5CFF)
val Coral = Color(0xFFFF7A8A)
val Ink = Color(0xFF12101C)
val Panel = Color(0xFF1E1A2E)
val Gold = Color(0xFFFFC857)
val BrandBrush = Brush.linearGradient(listOf(Violet, Coral))

private val scheme = darkColorScheme(
    primary = Violet,
    onPrimary = Color.White,
    secondary = Coral,
    background = Ink,
    surface = Ink,
    surfaceVariant = Panel,
    surfaceContainer = Panel,
    onBackground = Color(0xFFECE8F6),
    onSurface = Color(0xFFECE8F6),
    onSurfaceVariant = Color(0xFFB4ADC8),
)

@Composable
fun GlowkitTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = scheme, content = content)
