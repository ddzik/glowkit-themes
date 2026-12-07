package com.glowkit.themes.data

import com.glowkit.themes.R

data class WidgetStyle(
    val id: String,
    val name: String,
    val background: Int,      // drawable resource
    val textColor: Int,       // ARGB
    val previewColors: List<Long>,
    val premium: Boolean,
)

val widgetStyles = listOf(
    WidgetStyle("glass", "Frost Glass", R.drawable.widget_bg_glass, 0xFFFFFFFF.toInt(), listOf(0x55FFFFFF, 0x33FFFFFF), false),
    WidgetStyle("midnight", "Midnight", R.drawable.widget_bg_midnight, 0xFFE8E3FF.toInt(), listOf(0xFF1B1036, 0xFF3D2C8D), false),
    WidgetStyle("sunset", "Sunset", R.drawable.widget_bg_sunset, 0xFFFFFFFF.toInt(), listOf(0xFF6A2C91, 0xFFFF7A8A), true),
    WidgetStyle("lagoon", "Lagoon", R.drawable.widget_bg_lagoon, 0xFFFFFFFF.toInt(), listOf(0xFF03223F, 0xFF0B7A75), true),
    WidgetStyle("paper", "Paper", R.drawable.widget_bg_paper, 0xFF2B2B2B.toInt(), listOf(0xFFFFF8EE, 0xFFF1E6D6), true),
)

fun widgetStyleById(id: String) = widgetStyles.firstOrNull { it.id == id } ?: widgetStyles.first()
