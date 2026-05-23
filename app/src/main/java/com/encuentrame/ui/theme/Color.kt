package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// ==========================================
// COLOR SCIENCE FOR ENGAGEMENT & RETENTION
// ==========================================
// Warm Coral/Terracotta (prompts empathy, dopamine, connection, and action)
val CoralPrimaryLight = Color(0xFFE27B6E)
val CoralPrimaryDark = Color(0xFFFF9E9D)

// Calm Sage Teal (induces trust, security, tranquility, and long-session comfort)
val SageSecondaryLight = Color(0xFF7EB5A6)
val SageSecondaryDark = Color(0xFF90C2B6)

// Radiant Warm Amber (reward signals, positive reinforcement, warm family feeling)
val AmberTertiaryLight = Color(0xFFFBC490)
val AmberTertiaryDark = Color(0xFFFFD3B6)

// Warm Alabaster Cream Backgrounds (highly eye-pleasing, reduces screen fatigue)
val AlabasterBackgroundLight = Color(0xFFFFF0E5)
val DeepSlateBackgroundDark = Color(0xFF241A18)

// Surface and Accent Colors
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceDark = Color(0xFF2D201E)

val CharcoalTextLight = Color(0xFF3D2D29)
val WhisperTextDark = Color(0xFFECE0DF)

val BorderLight = Color(0xFFF7ECE6)
val BorderDark = Color(0xFF3A2B29)

// Semantic States: Urgent / Error (10% accent role in critical contexts)
val UrgentRedLight = Color(0xFFD32F2F)
val UrgentRedDark = Color(0xFFEF5350)

// Semantic States: Success / Connected (API badges, verification)
val SuccessGreenLight = Color(0xFF388E3C)
val SuccessGreenDark = Color(0xFF66BB6A)

// Muted Text & Icons (replaces Color.Gray for theme-aware disabled/secondary text)
val MutedTextLight = Color(0xFF9E8E88)
val MutedTextDark = Color(0xFF8A7E7C)

// Disabled / Inactive Surface (replaces Color.LightGray)
val DisabledSurfaceLight = Color(0xFFE8E0DC)
val DisabledSurfaceDark = Color(0xFF3D302D)

// ==========================================
// GOLDEN RATIO (PROPORCIÓN ÁUREA) & FIBONACCI SP0, 5, 8, 13, 21, 34, 55, 89
// ==========================================
object AuraSpacing {
    val Tiny = 5.dp        // Fibo 5
    val Compact = 8.dp     // Fibo 8
    val Medium = 13.dp     // Fibo 13 (Golden Medium)
    val Large = 21.dp      // Fibo 21 (Golden Padding)
    val ExtraLarge = 34.dp // Fibo 34 (Golden Focal Space)
    val Huge = 55.dp       // Fibo 55
    val Giant = 89.dp      // Fibo 89
}

object AuraRadius {
    val Compact = 12.dp
    val Medium = 20.dp     // Perfectly balanced aesthetic curve
    val Large = 28.dp
    val Circular = 50.dp
    val Card = 24.dp
    val Pill = 50.dp
}
