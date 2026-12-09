package com.example.spotifly.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

@Composable
fun spotiflyColorScheme(accent: AccentTheme, palette: SpotiflyPalette) =
    if (palette.isDark) {
        darkColorScheme(
            primary = accent.primary,
            onPrimary = palette.onAccent,
            primaryContainer = palette.card,
            onPrimaryContainer = palette.textPrimary,
            secondary = accent.bright,
            onSecondary = palette.onAccent,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.card,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.divider,
            error = palette.error,
            onError = palette.textPrimary
        )
    } else {
        lightColorScheme(
            primary = accent.primary,
            onPrimary = palette.onAccent,
            primaryContainer = palette.card,
            onPrimaryContainer = palette.textPrimary,
            secondary = accent.bright,
            onSecondary = palette.onAccent,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.card,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.divider,
            error = palette.error,
            onError = palette.textPrimary
        )
    }

@Composable
fun SpotiflyTheme(
    accent: AccentTheme = DefaultAccentTheme,
    darkTheme: Boolean = true,
    reduceMotion: Boolean = false,
    motion3dEnabled: Boolean = true,
    lowPowerMode: Boolean = false,
    lyricOffsetMs: Long = 0L,
    secretPalette: String = "DEFAULT",
    audioReactiveEnergy: Float = 0f,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkPalette else LightPalette
    CompositionLocalProvider(
        LocalAccentTheme provides accent,
        LocalSpotiflyPalette provides palette,
        LocalReduceMotion provides reduceMotion,
        LocalMotion3DEnabled provides motion3dEnabled,
        LocalLowPowerMode provides lowPowerMode,
        LocalLyricOffsetMs provides lyricOffsetMs,
        LocalSecretPalette provides secretPalette,
        LocalAudioReactiveEnergy provides audioReactiveEnergy
    ) {
        MaterialTheme(
            colorScheme = spotiflyColorScheme(accent, palette),
            typography = Typography,
            content = content
        )
    }
}
