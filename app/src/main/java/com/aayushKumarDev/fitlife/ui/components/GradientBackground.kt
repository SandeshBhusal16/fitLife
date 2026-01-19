package com.aayushKumarDev.fitlife.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aayushKumarDev.fitlife.ui.theme.*

/**
 * Enum defining gradient types for different screen categories.
 */
enum class GradientType {
    AUTH,           // Login, Register - Energetic, neon glow
    LIST,           // RoutineList, ExerciseList - Subtle ambient
    DETAIL,         // RoutineDetail, ExerciseDetail - Focused accent
    FORM,           // AddEditRoutine, AddEditExercise - Clean minimal
    CHECKLIST       // Checklist - Achievement glow
}

// ==================== Neon Dark Theme Gradients ====================

private val authGradient = Brush.verticalGradient(
    colors = listOf(
        SpaceBlack,
        Color(0xFF0D0D1A),
        Color(0xFF0A0F1A),
        SpaceBlack
    )
)

private val authGlowGradient = Brush.radialGradient(
    colors = listOf(
        NeonCyan.copy(alpha = 0.15f),
        NeonPurple.copy(alpha = 0.08f),
        Color.Transparent
    )
)

private val listGradient = Brush.verticalGradient(
    colors = listOf(
        SpaceBlack,
        SpaceDeep,
        SpaceDark,
        SpaceBlack
    )
)

private val listAccentGradient = Brush.linearGradient(
    colors = listOf(
        NeonPurple.copy(alpha = 0.05f),
        NeonCyan.copy(alpha = 0.03f),
        Color.Transparent
    )
)

private val detailGradient = Brush.verticalGradient(
    colors = listOf(
        SpaceBlack,
        Color(0xFF0A0A14),
        Color(0xFF0D0D18),
        SpaceBlack
    )
)

private val detailGlowGradient = Brush.radialGradient(
    colors = listOf(
        NeonPink.copy(alpha = 0.08f),
        NeonPurple.copy(alpha = 0.04f),
        Color.Transparent
    )
)

private val formGradient = Brush.verticalGradient(
    colors = listOf(
        SpaceBlack,
        SpaceDeep,
        SpaceBlack
    )
)

private val checklistGradient = Brush.verticalGradient(
    colors = listOf(
        SpaceBlack,
        Color(0xFF0A100A),
        Color(0xFF0D140D),
        SpaceBlack
    )
)

private val checklistGlowGradient = Brush.radialGradient(
    colors = listOf(
        NeonGreen.copy(alpha = 0.1f),
        NeonCyan.copy(alpha = 0.05f),
        Color.Transparent
    )
)

/**
 * Returns the appropriate gradient brush for the given type.
 */
private fun getGradient(type: GradientType): Brush {
    return when (type) {
        GradientType.AUTH -> authGradient
        GradientType.LIST -> listGradient
        GradientType.DETAIL -> detailGradient
        GradientType.FORM -> formGradient
        GradientType.CHECKLIST -> checklistGradient
    }
}

/**
 * Returns the accent glow gradient for the given type.
 */
private fun getGlowGradient(type: GradientType): Brush? {
    return when (type) {
        GradientType.AUTH -> authGlowGradient
        GradientType.LIST -> listAccentGradient
        GradientType.DETAIL -> detailGlowGradient
        GradientType.CHECKLIST -> checklistGlowGradient
        GradientType.FORM -> null
    }
}

/**
 * Composable that provides a neon gradient background with optional glow effect.
 */
@Composable
fun GradientBackground(
    gradientType: GradientType,
    modifier: Modifier = Modifier,
    isDarkTheme: Boolean = true, // Always dark for neon effect
    content: @Composable BoxScope.() -> Unit
) {
    val gradient = getGradient(gradientType)
    val glowGradient = getGlowGradient(gradientType)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(brush = gradient)
    ) {
        // Add glow overlay if available
        glowGradient?.let { glow ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(brush = glow)
            )
        }
        content()
    }
}

/**
 * A Scaffold with neon gradient background support.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GradientScaffold(
    gradientType: GradientType,
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    floatingActionButtonPosition: FabPosition = FabPosition.End,
    content: @Composable (PaddingValues) -> Unit
) {
    GradientBackground(
        gradientType = gradientType
    ) {
        Scaffold(
            modifier = modifier,
            topBar = topBar,
            bottomBar = bottomBar,
            snackbarHost = snackbarHost,
            floatingActionButton = floatingActionButton,
            floatingActionButtonPosition = floatingActionButtonPosition,
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            content = content
        )
    }
}

/**
 * Glassmorphism card with blur effect and neon border.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    glowColor: Color = NeonCyan,
    borderWidth: Dp = 1.dp,
    cornerRadius: Dp = 16.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        GlassWhite,
                        GlassHighlight
                    )
                )
            )
            .border(
                width = borderWidth,
                brush = Brush.linearGradient(
                    colors = listOf(
                        glowColor.copy(alpha = 0.5f),
                        glowColor.copy(alpha = 0.2f),
                        GlassBorder
                    )
                ),
                shape = RoundedCornerShape(cornerRadius)
            )
    ) {
        content()
    }
}

/**
 * Neon border effect modifier.
 */
@Composable
fun Modifier.neonBorder(
    color: Color = NeonCyan,
    borderWidth: Dp = 1.dp,
    cornerRadius: Dp = 12.dp
): Modifier = this.border(
    width = borderWidth,
    brush = Brush.linearGradient(
        colors = listOf(
            color.copy(alpha = 0.8f),
            color.copy(alpha = 0.4f),
            color.copy(alpha = 0.2f)
        )
    ),
    shape = RoundedCornerShape(cornerRadius)
)

/**
 * Neon glow background effect.
 */
@Composable
fun Modifier.neonGlow(
    color: Color = NeonCyan,
    alpha: Float = 0.1f
): Modifier = this.background(
    brush = Brush.radialGradient(
        colors = listOf(
            color.copy(alpha = alpha),
            Color.Transparent
        )
    )
)

/**
 * Creates a horizontal neon gradient for buttons and highlights.
 */
fun neonButtonGradient(
    startColor: Color = NeonCyan,
    endColor: Color = NeonPurple
): Brush = Brush.horizontalGradient(
    colors = listOf(startColor, endColor)
)

/**
 * Creates a shimmer/glow effect gradient.
 */
fun neonShimmerGradient(
    color: Color = NeonCyan
): Brush = Brush.linearGradient(
    colors = listOf(
        color.copy(alpha = 0.0f),
        color.copy(alpha = 0.3f),
        color.copy(alpha = 0.0f)
    )
)
