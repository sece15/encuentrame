package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

// ==========================================
// CUSTOM SEMANTIC COLORS (Beyond Material3 slots)
// ==========================================
data class EncuentrameColors(
    val urgentRed: Color = UrgentRedLight,
    val successGreen: Color = SuccessGreenLight,
    val mutedText: Color = MutedTextLight,
    val disabledSurface: Color = DisabledSurfaceLight
)

val LocalEncuentrameColors = staticCompositionLocalOf { EncuentrameColors() }

// Convenience extension: MaterialTheme.encuentrameColors.urgentRed
val MaterialTheme.encuentrameColors: EncuentrameColors
    @Composable
    get() = LocalEncuentrameColors.current

private val LightEncuentrameColors = EncuentrameColors(
    urgentRed = UrgentRedLight,
    successGreen = SuccessGreenLight,
    mutedText = MutedTextLight,
    disabledSurface = DisabledSurfaceLight
)

private val DarkEncuentrameColors = EncuentrameColors(
    urgentRed = UrgentRedDark,
    successGreen = SuccessGreenDark,
    mutedText = MutedTextDark,
    disabledSurface = DisabledSurfaceDark
)

private val LightColorScheme = lightColorScheme(
    primary = CoralPrimaryLight,
    onPrimary = SurfaceLight,
    secondary = SageSecondaryLight,
    onSecondary = SurfaceLight,
    tertiary = AmberTertiaryLight,
    onTertiary = CharcoalTextLight,
    background = AlabasterBackgroundLight,
    onBackground = CharcoalTextLight,
    surface = SurfaceLight,
    onSurface = CharcoalTextLight,
    outline = BorderLight,
    primaryContainer = Color(0xFFFBECEC), // Soft warm peach/coral container
    onPrimaryContainer = CoralPrimaryLight,
    secondaryContainer = Color(0xFFEBF6F3), // Tender sage container
    onSecondaryContainer = SageSecondaryLight,
    tertiaryContainer = Color(0xFFFEF4EB), // Cozy cream amber container
    onTertiaryContainer = AmberTertiaryLight,
    surfaceVariant = Color(0xFFFFF7F2), // Accent tender surface
    onSurfaceVariant = CharcoalTextLight
)

private val DarkColorScheme = darkColorScheme(
    primary = CoralPrimaryDark,
    onPrimary = DeepSlateBackgroundDark,
    secondary = SageSecondaryDark,
    onSecondary = DeepSlateBackgroundDark,
    tertiary = AmberTertiaryDark,
    onTertiary = DeepSlateBackgroundDark,
    background = DeepSlateBackgroundDark,
    onBackground = WhisperTextDark,
    surface = SurfaceDark,
    onSurface = WhisperTextDark,
    outline = BorderDark,
    primaryContainer = Color(0xFF422E2C), // Sweet dark warm chocolate primary container
    onPrimaryContainer = CoralPrimaryDark,
    secondaryContainer = Color(0xFF263331), // Sweet dark sage container
    onSecondaryContainer = SageSecondaryDark,
    tertiaryContainer = Color(0xFF42372C), // Cozy dark amber container
    onTertiaryContainer = AmberTertiaryDark,
    surfaceVariant = Color(0xFF332523), // Dark warm accent Chocolate surface
    onSurfaceVariant = WhisperTextDark
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Let's keep our carefully-crafted color palette by default unless dynamic is requested
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val encuentrameColors = if (darkTheme) DarkEncuentrameColors else LightEncuentrameColors

    CompositionLocalProvider(LocalEncuentrameColors provides encuentrameColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
