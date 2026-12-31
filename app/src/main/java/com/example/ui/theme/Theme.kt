package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.AccentPreset
import com.example.data.ThemeMode

data class NexoraGlassTokens(
    val isDark: Boolean,
    val accent: Color,
    val accentGlow: Color,
    val glassFillAlpha: Float,
    val blurIntensityDp: Float,
    val surfaceGlass: Color,
    val surfaceGlassElevated: Color,
    val borderHighlight: Color,
    val borderSubtle: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val iconBadgeInactive: Color,
    val iconBadgeActive: Color,
    val iconOnActive: Color,
    val animationSpeed: Float,
    val animationsEnabled: Boolean
)

val LocalNexoraGlass = staticCompositionLocalOf {
    NexoraGlassTokens(
        isDark = true,
        accent = NexoraEmerald,
        accentGlow = NexoraEmeraldGlow,
        glassFillAlpha = 0.26f,
        blurIntensityDp = 16f,
        surfaceGlass = Color(0x421D2330),
        surfaceGlassElevated = Color(0x66272F40),
        borderHighlight = GlassBorderLight,
        borderSubtle = GlassBorderSubtle,
        textPrimary = NexoraTextLight,
        textSecondary = NexoraTextMutedLight,
        iconBadgeInactive = Color(0x38FFFFFF),
        iconBadgeActive = Color(0xFFFFFFFF),
        iconOnActive = NexoraTextDark,
        animationSpeed = 1.0f,
        animationsEnabled = true
    )
}

private val NexoraShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun NexoraLauncherTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    accentPreset: AccentPreset = AccentPreset.EMERALD,
    glassTransparency: Float = 0.28f,
    blurIntensity: Float = 16f,
    animationSpeed: Float = 1.0f,
    animationsEnabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val accent = accentPreset.color
    val accentGlow = accentPreset.glowColor
    val clampedAlpha = glassTransparency.coerceIn(0.12f, 0.78f)

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = accent,
            onPrimary = NexoraObsidian,
            primaryContainer = accent.copy(alpha = 0.22f),
            onPrimaryContainer = NexoraTextLight,
            secondary = NexoraCyan,
            onSecondary = NexoraObsidian,
            tertiary = NexoraViolet,
            background = NexoraObsidian,
            onBackground = NexoraTextLight,
            surface = NexoraAbyss,
            onSurface = NexoraTextLight,
            surfaceVariant = NexoraSlate,
            onSurfaceVariant = NexoraTextMutedLight,
            outline = GlassBorderSubtle
        )
    } else {
        lightColorScheme(
            primary = accentGlow,
            onPrimary = Color.White,
            primaryContainer = accent.copy(alpha = 0.22f),
            onPrimaryContainer = NexoraTextDark,
            secondary = Color(0xFF0284C7),
            onSecondary = Color.White,
            tertiary = Color(0xFF7C3AED),
            background = NexoraLightSurface,
            onBackground = NexoraTextDark,
            surface = Color.White,
            onSurface = NexoraTextDark,
            surfaceVariant = NexoraLightSurfaceVariant,
            onSurfaceVariant = NexoraTextMutedDark,
            outline = GlassBorderDark
        )
    }

    val glassTokens = if (isDark) {
        NexoraGlassTokens(
            isDark = true,
            accent = accent,
            accentGlow = accentGlow,
            glassFillAlpha = clampedAlpha,
            blurIntensityDp = blurIntensity.coerceIn(0f, 28f),
            surfaceGlass = Color(0xFF282E3B).copy(alpha = clampedAlpha),
            surfaceGlassElevated = Color(0xFF343B4D).copy(alpha = (clampedAlpha + 0.14f).coerceAtMost(0.86f)),
            borderHighlight = Color.White.copy(alpha = 0.42f),
            borderSubtle = Color.White.copy(alpha = 0.16f),
            textPrimary = NexoraTextLight,
            textSecondary = NexoraTextMutedLight,
            iconBadgeInactive = Color.White.copy(alpha = 0.18f),
            iconBadgeActive = Color.White,
            iconOnActive = Color(0xFF0F172A),
            animationSpeed = animationSpeed.coerceIn(0.5f, 2.0f),
            animationsEnabled = animationsEnabled
        )
    } else {
        NexoraGlassTokens(
            isDark = false,
            accent = accentGlow,
            accentGlow = accent,
            glassFillAlpha = clampedAlpha,
            blurIntensityDp = blurIntensity.coerceIn(0f, 28f),
            surfaceGlass = Color.White.copy(alpha = (clampedAlpha + 0.28f).coerceAtMost(0.88f)),
            surfaceGlassElevated = Color.White.copy(alpha = (clampedAlpha + 0.42f).coerceAtMost(0.95f)),
            borderHighlight = Color.White.copy(alpha = 0.85f),
            borderSubtle = Color(0xFF0F172A).copy(alpha = 0.14f),
            textPrimary = NexoraTextDark,
            textSecondary = NexoraTextMutedDark,
            iconBadgeInactive = Color(0xFF0F172A).copy(alpha = 0.10f),
            iconBadgeActive = Color(0xFF0F172A),
            iconOnActive = Color.White,
            animationSpeed = animationSpeed.coerceIn(0.5f, 2.0f),
            animationsEnabled = animationsEnabled
        )
    }

    CompositionLocalProvider(LocalNexoraGlass provides glassTokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = NexoraShapes,
            content = content
        )
    }
}
