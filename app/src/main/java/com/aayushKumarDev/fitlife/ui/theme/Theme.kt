package com.aayushKumarDev.fitlife.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Neon Cyberpunk dark color scheme.
 * This theme is always dark for the cyberpunk aesthetic.
 */
private val NeonDarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = SpaceBlack,
    primaryContainer = NeonCyanDark,
    onPrimaryContainer = NeonCyanLight,

    secondary = NeonPink,
    onSecondary = SpaceBlack,
    secondaryContainer = NeonPinkDark,
    onSecondaryContainer = NeonPinkLight,

    tertiary = NeonPurple,
    onTertiary = SpaceBlack,
    tertiaryContainer = NeonPurpleDark,
    onTertiaryContainer = NeonPurpleLight,

    error = ErrorNeon,
    onError = SpaceBlack,
    errorContainer = Color(0xFF3D1515),
    onErrorContainer = ErrorNeonLight,

    background = SpaceBlack,
    onBackground = TextPrimary,

    surface = SurfaceDarkest,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceDark,
    onSurfaceVariant = TextSecondary,

    outline = CardBorder,
    outlineVariant = InputBorder,

    inverseSurface = TextPrimary,
    inverseOnSurface = SpaceBlack,
    inversePrimary = NeonCyanDark,

    surfaceTint = NeonCyan.copy(alpha = 0.1f)
)

/**
 * FitLife Neon Theme composable.
 *
 * This theme provides a dark cyberpunk/neon aesthetic.
 * The app is always in dark mode for the intended visual effect.
 *
 * @param darkTheme Ignored - always uses dark theme for neon effect
 * @param content The composable content to be themed
 */
@Composable
fun FitLifeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Always use dark scheme for neon effect
    val colorScheme = NeonDarkColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = SpaceBlack.toArgb()
            window.navigationBarColor = SpaceBlack.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
