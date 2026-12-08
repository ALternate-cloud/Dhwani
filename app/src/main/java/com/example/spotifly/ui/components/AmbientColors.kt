package com.example.spotifly.ui.components

import android.content.Context
import android.graphics.drawable.BitmapDrawable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.ColorUtils
import androidx.palette.graphics.Palette
import coil.imageLoader
import coil.request.ImageRequest
import com.example.spotifly.theme.DefaultAccentTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Immutable
data class LiveArtPalette(
    val dominant: Color = Color(0xFF101828),
    val deckSurface: Color = Color(0xFF131D30),
    val accent: Color = DefaultAccentTheme.primary,
    val accentBright: Color = DefaultAccentTheme.bright
)

/**
 * Extracts a representative color from the artwork so the full player can tint
 * its background with the album's vibe. Returns null on any failure — callers
 * must fall back to the static gradient.
 */
suspend fun extractAmbientColor(context: Context, model: Any?): Color? = withContext(Dispatchers.IO) {
    extractLiveArtPalette(context, model)?.dominant
}

/**
 * Extracts a rich live palette (dominant, darkened deck surface, and contrast-adjusted
 * accent) from album art. Returns null if no artwork or extraction fails so callers
 * can fall back to Electric Blue.
 */
suspend fun extractLiveArtPalette(
    context: Context,
    model: Any?,
    fallbackAccent: Color = DefaultAccentTheme.primary,
    fallbackBright: Color = DefaultAccentTheme.bright
): LiveArtPalette? = withContext(Dispatchers.IO) {
    runCatching {
        if (model == null) return@runCatching null
        val request = ImageRequest.Builder(context)
            .data(model)
            .allowHardware(false)
            .size(96)
            .build()
        val drawable = context.imageLoader.execute(request).drawable
        val bitmap = (drawable as? BitmapDrawable)?.bitmap ?: return@runCatching null
        val palette = Palette.from(bitmap).clearFilters().maximumColorCount(16).generate()

        val domSwatch = palette.dominantSwatch
            ?: palette.mutedSwatch
            ?: palette.vibrantSwatch
            ?: palette.swatches.maxByOrNull { it.population }
            ?: return@runCatching null

        val accSwatch = palette.vibrantSwatch
            ?: palette.lightVibrantSwatch
            ?: palette.darkVibrantSwatch
            ?: domSwatch

        val dominantDark = darkenForContrast(Color(domSwatch.rgb), targetLightness = 0.14f, minSaturation = 0.25f)
        val deckColor = darkenForContrast(Color(domSwatch.rgb), targetLightness = 0.18f, minSaturation = 0.35f)
        val accentColor = brightenForContrast(Color(accSwatch.rgb), minLightness = 0.52f, fallback = fallbackAccent)
        val brightColor = brightenForContrast(Color(accSwatch.rgb), minLightness = 0.68f, fallback = fallbackBright)

        LiveArtPalette(
            dominant = dominantDark,
            deckSurface = deckColor,
            accent = accentColor,
            accentBright = brightColor
        )
    }.getOrNull()
}

private fun darkenForContrast(color: Color, targetLightness: Float, minSaturation: Float): Color {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(color.toArgb(), hsl)
    hsl[1] = hsl[1].coerceAtLeast(minSaturation).coerceAtMost(0.75f)
    hsl[2] = targetLightness.coerceIn(0.08f, 0.26f)
    return Color(ColorUtils.HSLToColor(hsl))
}

private fun brightenForContrast(color: Color, minLightness: Float, fallback: Color): Color {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(color.toArgb(), hsl)
    if (hsl[1] < 0.12f) return fallback
    hsl[1] = hsl[1].coerceIn(0.45f, 0.92f)
    hsl[2] = hsl[2].coerceIn(minLightness, 0.78f)
    return Color(ColorUtils.HSLToColor(hsl))
}
