package com.vibecoding.android.presentation.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = NeonPurple,
    onPrimary = TrueBlack,
    primaryContainer = NeonPurpleMuted,
    onPrimaryContainer = GhostWhite,
    secondary = ElectricBlue,
    onSecondary = TrueBlack,
    secondaryContainer = ElectricBlueMuted,
    onSecondaryContainer = GhostWhite,
    tertiary = MintGreen,
    onTertiary = TrueBlack,
    tertiaryContainer = MintGreenMuted,
    onTertiaryContainer = GhostWhite,
    background = TrueBlack,
    onBackground = GhostWhite,
    surface = DarkSlate,
    onSurface = GhostWhite,
    surfaceVariant = Slate800,
    onSurfaceVariant = MutedText,
    surfaceTint = NeonPurple,
    inverseSurface = GhostWhite,
    inverseOnSurface = TrueBlack,
    error = CoralRed,
    onError = TrueBlack,
    errorContainer = CoralRedMuted,
    onErrorContainer = GhostWhite,
    outline = Slate700,
    outlineVariant = Slate800,
    scrim = Color(0xCC000000)
)

private val LightColorScheme = lightColorScheme(
    primary = NeonPurple,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF3E8FF),
    onPrimaryContainer = Slate900,
    secondary = ElectricBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0FCFF),
    onSecondaryContainer = Slate900,
    tertiary = MintGreen,
    onTertiary = TrueBlack,
    tertiaryContainer = Color(0xFFE0FFF4),
    onTertiaryContainer = Slate900,
    background = GhostWhite,
    onBackground = Slate900,
    surface = Color.White,
    onSurface = Slate900,
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Slate600,
    error = CoralRed,
    onError = Color.White,
    outline = Slate600
)

data class ExtendedColors(
    val glass: Color = GlassWhite,
    val glassStrong: Color = GlassWhiteStrong,
    val glassBorder: Color = GlassBorder,
    val accentPurple: Color = NeonPurple,
    val accentBlue: Color = ElectricBlue,
    val accentGreen: Color = MintGreen,
    val accentYellow: Color = SolarYellow,
    val accentRed: Color = CoralRed
)

val LocalExtendedColors = staticCompositionLocalOf { ExtendedColors() }

@Composable
fun VibeCodingTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val extendedColors = ExtendedColors(
        glass = if (darkTheme) GlassWhite else Color(0x1A000000),
        glassStrong = if (darkTheme) GlassWhiteStrong else Color(0x26000000),
        glassBorder = if (darkTheme) GlassBorder else Color(0x1A000000)
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            val windowInsetsController = WindowCompat.getInsetsController(window, view)
            windowInsetsController.isAppearanceLightStatusBars = !darkTheme
            windowInsetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = VibeShapes,
            content = content
        )
    }
}

object VibeTheme {
    val extendedColors: ExtendedColors
        @Composable
        get() = LocalExtendedColors.current
}
