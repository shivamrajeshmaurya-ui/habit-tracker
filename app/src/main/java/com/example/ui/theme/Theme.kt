package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.AccentPalette

@Immutable
data class LiquidGlassColors(
    val isDark: Boolean,
    val canvasTop: Color,
    val canvasMid: Color,
    val canvasBottom: Color,
    val orbPrimary: Color,
    val orbSecondary: Color,
    val orbTertiary: Color,
    val glassFillTop: Color,
    val glassFillBottom: Color,
    val glassNavTop: Color,
    val glassNavBottom: Color,
    val glassBorderHighlight: Color,
    val glassBorderMid: Color,
    val glassBorderSubtle: Color,
    val specularSheen: Color,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val accentGlow: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val success: Color,
    val flameStart: Color,
    val flameEnd: Color,
    val danger: Color,
    val trackBackground: Color
)

val LocalLiquidGlass = staticCompositionLocalOf {
    buildLiquidGlassColors(isDark = true, accent = AccentPalette.SAPPHIRE)
}

fun buildLiquidGlassColors(isDark: Boolean, accent: AccentPalette): LiquidGlassColors {
    val primary = Color(accent.primaryHex)
    val secondary = Color(accent.secondaryHex)
    val glow = Color(accent.glowHex)

    return if (isDark) {
        LiquidGlassColors(
            isDark = true,
            canvasTop = ObsidianTop,
            canvasMid = ObsidianMid,
            canvasBottom = ObsidianBottom,
            orbPrimary = primary.copy(alpha = 0.24f),
            orbSecondary = secondary.copy(alpha = 0.22f),
            orbTertiary = EmeraldComplete.copy(alpha = 0.12f),
            glassFillTop = Color.White.copy(alpha = 0.115f),
            glassFillBottom = Color.White.copy(alpha = 0.045f),
            glassNavTop = Color(0xFF131C30).copy(alpha = 0.90f),
            glassNavBottom = Color(0xFF0A101F).copy(alpha = 0.94f),
            glassBorderHighlight = Color.White.copy(alpha = 0.28f),
            glassBorderMid = Color.White.copy(alpha = 0.09f),
            glassBorderSubtle = primary.copy(alpha = 0.16f),
            specularSheen = Color.White.copy(alpha = 0.16f),
            accentPrimary = primary,
            accentSecondary = secondary,
            accentGlow = glow,
            textPrimary = DarkTextPrimary,
            textSecondary = DarkTextSecondary,
            textTertiary = DarkTextTertiary,
            success = EmeraldComplete,
            flameStart = FlameGold,
            flameEnd = FlameCoral,
            danger = RoseDanger,
            trackBackground = Color.White.copy(alpha = 0.09f)
        )
    } else {
        LiquidGlassColors(
            isDark = false,
            canvasTop = PorcelainTop,
            canvasMid = PorcelainMid,
            canvasBottom = PorcelainBottom,
            orbPrimary = primary.copy(alpha = 0.20f),
            orbSecondary = secondary.copy(alpha = 0.15f),
            orbTertiary = EmeraldComplete.copy(alpha = 0.12f),
            glassFillTop = Color.White.copy(alpha = 0.84f),
            glassFillBottom = Color.White.copy(alpha = 0.62f),
            glassNavTop = Color.White.copy(alpha = 0.92f),
            glassNavBottom = Color(0xFFF1F5FD).copy(alpha = 0.95f),
            glassBorderHighlight = Color.White.copy(alpha = 0.95f),
            glassBorderMid = Color(0xFFCBD5E1).copy(alpha = 0.55f),
            glassBorderSubtle = primary.copy(alpha = 0.22f),
            specularSheen = Color.White.copy(alpha = 0.65f),
            accentPrimary = secondary,
            accentSecondary = primary,
            accentGlow = glow,
            textPrimary = LightTextPrimary,
            textSecondary = LightTextSecondary,
            textTertiary = LightTextTertiary,
            success = Color(0xFF10B981),
            flameStart = Color(0xFFF59E0B),
            flameEnd = Color(0xFFEA580C),
            danger = Color(0xFFE11D48),
            trackBackground = Color(0xFF0F172A).copy(alpha = 0.08f)
        )
    }
}

private val HabitFlowShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun HabitFlowTheme(
    darkTheme: Boolean = true,
    accentPalette: AccentPalette = AccentPalette.SAPPHIRE,
    content: @Composable () -> Unit
) {
    val targetGlass = buildLiquidGlassColors(darkTheme, accentPalette)
    val animPrimary by animateColorAsState(targetGlass.accentPrimary, tween(350), label = "accentPrimary")
    val animSecondary by animateColorAsState(targetGlass.accentSecondary, tween(350), label = "accentSecondary")
    val animCanvasTop by animateColorAsState(targetGlass.canvasTop, tween(350), label = "canvasTop")
    val animCanvasBottom by animateColorAsState(targetGlass.canvasBottom, tween(350), label = "canvasBottom")

    val glass = targetGlass.copy(
        accentPrimary = animPrimary,
        accentSecondary = animSecondary,
        canvasTop = animCanvasTop,
        canvasBottom = animCanvasBottom
    )

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = glass.accentPrimary,
            onPrimary = Color(0xFF050A14),
            secondary = glass.accentSecondary,
            onSecondary = Color.White,
            tertiary = glass.success,
            background = glass.canvasTop,
            onBackground = glass.textPrimary,
            surface = DarkSurface,
            onSurface = glass.textPrimary,
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = glass.textSecondary,
            outline = glass.glassBorderMid,
            error = glass.danger
        )
    } else {
        lightColorScheme(
            primary = glass.accentPrimary,
            onPrimary = Color.White,
            secondary = glass.accentSecondary,
            onSecondary = Color.White,
            tertiary = glass.success,
            background = glass.canvasTop,
            onBackground = glass.textPrimary,
            surface = LightSurface,
            onSurface = glass.textPrimary,
            surfaceVariant = LightSurfaceVariant,
            onSurfaceVariant = glass.textSecondary,
            outline = glass.glassBorderMid,
            error = glass.danger
        )
    }

    CompositionLocalProvider(LocalLiquidGlass provides glass) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = HabitFlowTypography,
            shapes = HabitFlowShapes,
            content = content
        )
    }
}
