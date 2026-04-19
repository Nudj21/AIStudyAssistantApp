package com.kumarnishith.aistudyassistantapp.ui.theme

import androidx.compose.ui.graphics.Color

// Light Colors (Kept for compatibility, but making them sleeker)
val PrimaryLight = Color(0xFF4F46E5) // Indigo
val OnPrimaryLight = Color(0xFFFFFFFF)
val PrimaryContainerLight = Color(0xFFE0E7FF)
val OnPrimaryContainerLight = Color(0xFF1E1B4B)
val SecondaryLight = Color(0xFF10B981) // Emerald Green
val OnSecondaryLight = Color(0xFFFFFFFF)
val SecondaryContainerLight = Color(0xFFD1FAE5)
val OnSecondaryContainerLight = Color(0xFF064E3B)
val TertiaryLight = Color(0xFF8B5CF6) // Violet for AI
val OnTertiaryLight = Color(0xFFFFFFFF)
val TertiaryContainerLight = Color(0xFFEDE9FE)
val OnTertiaryContainerLight = Color(0xFF4C1D95)
val BackgroundLight = Color(0xFFF8FAFC) // Slate 50
val SurfaceLight = Color(0xFFFFFFFF)
val OnBackgroundLight = Color(0xFF0F172A)
val OnSurfaceLight = Color(0xFF0F172A)

// Dark Colors - Focus of the new design
val PrimaryDark = Color(0xFF818CF8) // Soft Indigo
val OnPrimaryDark = Color(0xFF312E81)
val PrimaryContainerDark = Color(0xFF4338CA)
val OnPrimaryContainerDark = Color(0xFFE0E7FF)
val SecondaryDark = Color(0xFF34D399) // Soft Emerald
val OnSecondaryDark = Color(0xFF064E3B)
val SecondaryContainerDark = Color(0xFF059669)
val OnSecondaryContainerDark = Color(0xFFD1FAE5)
val TertiaryDark = Color(0xFFA78BFA) // Soft Violet
val OnTertiaryDark = Color(0xFF4C1D95)
val TertiaryContainerDark = Color(0xFF7C3AED)
val OnTertiaryContainerDark = Color(0xFFEDE9FE)

// Deep dark backgrounds
val BackgroundDark = Color(0xFF0B0F19) // Very Dark Slate
val SurfaceDark = Color(0xFF151D2C)
val OnBackgroundDark = Color(0xFFF8FAFC)
val OnSurfaceDark = Color(0xFFF8FAFC)

// Glassmorphism Light Colors
val LightGlassBackgroundStart = Color(0xFFEEF2FF) // Very light indigo
val LightGlassBackgroundEnd = Color(0xFFF0FDF4) // Very light emerald
val LightGlassSurface = Color(0x99FFFFFF) // 60% white (translucent)
val LightGlassBorder = Color(0x1A000000) // 10% black for border
val LightGlassContent = Color(0xFF0F172A) // Dark slate text

// Glassmorphism Dark Colors
val DarkGlassBackgroundStart = Color(0xFF0F172A)
val DarkGlassBackgroundEnd = Color(0xFF1E1B4B)
val DarkGlassSurface = Color(0x1AFFFFFF) // 10% white
val DarkGlassBorder = Color(0x33FFFFFF) // 20% white for border
val DarkGlassContent = Color(0xFFFFFFFF) // White text

// We define dummy default constants for backward compatibility while refactoring
val GlassBackgroundStart = LightGlassBackgroundStart
val GlassBackgroundEnd = LightGlassBackgroundEnd
val GlassSurfaceDark = LightGlassSurface
val GlassBorderDark = LightGlassBorder

data class GlassColors(
    val backgroundStart: Color,
    val backgroundEnd: Color,
    val surface: Color,
    val border: Color,
    val content: Color
)

val LocalGlassColors = androidx.compose.runtime.staticCompositionLocalOf {
    GlassColors(
        backgroundStart = Color.Unspecified,
        backgroundEnd = Color.Unspecified,
        surface = Color.Unspecified,
        border = Color.Unspecified,
        content = Color.Unspecified
    )
}

val StreakOrange = Color(0xFFF97316) // Orange 500