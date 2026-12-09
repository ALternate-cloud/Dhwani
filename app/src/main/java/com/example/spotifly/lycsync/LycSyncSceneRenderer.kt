package com.example.spotifly.lycsync

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.Typeface
import android.os.SystemClock
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.spotifly.data.prefs.UserPreferencesManager
import com.example.spotifly.player.MaxDevAudioEngine
import java.util.Random
import kotlin.math.max
import kotlin.math.sin

/**
 * Wallpaper-independent Canvas renderer for Rain/Snow/Glow atmosphere,
 * 28-band audio spectrum, and live synced lyrics.
 */
class LycSyncSceneRenderer(context: Context) {

    private val prefs = UserPreferencesManager.getInstance(context)
    private val engine = MaxDevAudioEngine.getInstance()

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        setShadowLayer(10f, 0f, 3f, 0xCC000000.toInt())
    }

    private var layout: StaticLayout? = null
    private var lastText = ""
    private var lastWidth = 0

    private val particleX = FloatArray(100)
    private val particleY = FloatArray(100)
    private val particleDepth = FloatArray(100)
    private val glowTransform = Matrix()
    private var glow: RadialGradient? = null
    private var glowColor = 0
    private var glowHeight = 0

    init {
        val random = Random(74821)
        for (i in particleX.indices) {
            particleX[i] = random.nextFloat()
            particleY[i] = random.nextFloat()
            particleDepth[i] = random.nextFloat()
        }
    }

    fun draw(canvas: Canvas, preview: Boolean = false) {
        val w = canvas.width.toFloat()
        val h = canvas.height.toFloat()
        if (w <= 0f || h <= 0f) return

        val now = SystemClock.elapsedRealtime()
        val playing = LycSyncBridge.isPlaying
        val phase = if (playing || preview) now / 9000.0 else 0.0

        canvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)

        // 1. Atmosphere (Rain / Snow / Glow / Off)
        when (prefs.lycSceneStyle.value) {
            "rain" -> drawRain(canvas, w, h, now)
            "snow" -> drawSnow(canvas, w, h, now)
            "glow" -> drawGlow(canvas, w, h, phase, LycSyncBridge.glowColor)
        }

        val visualiserColor = (LycSyncBridge.glowColor and 0x00FFFFFF) or 0xEB000000.toInt()

        // 2. 28-band Audio Spectrum
        if (prefs.lycShowSpectrum.value) {
            val rawBands = engine.spectrumBands.value
            val count = rawBands.size.coerceAtLeast(1)
            val usePreviewBars = preview && !playing && rawBands.all { it <= 0.001f }
            paint.shader = null
            paint.color = visualiserColor
            val step = w * 0.80f / count
            val t = now / 1000.0
            for (i in 0 until count) {
                val energy = if (usePreviewBars) {
                    (0.22f + 0.52f * (sin(t * 3.2 + i * 0.42).toFloat() * 0.5f + 0.5f) *
                        (1f - kotlin.math.abs(i - count / 2f) / (count * 0.7f))).coerceIn(0.08f, 0.92f)
                } else {
                    rawBands[i]
                }
                val x = w * 0.10f + i * step
                val barH = max(h * 0.003f, energy * h * 0.11f)
                canvas.drawRoundRect(
                    x, h * 0.86f - barH,
                    x + step * 0.55f, h * 0.86f,
                    step / 4f, step / 4f,
                    paint
                )
            }
        }

        // 3. Live Synced Lyrics (matched to visualiser color)
        if (prefs.lycShowLyrics.value) {
            var text = LycSyncBridge.activeLyric
            if (text.isBlank() && preview) {
                text = LycSyncBridge.title.ifBlank { "Your music.\nOver your own wallpaper." }
            }
            if (text.isNotBlank()) {
                val targetWidth = (w * 0.84f).toInt().coerceAtLeast(1)
                textPaint.color = visualiserColor
                if (text != lastText || targetWidth != lastWidth) {
                    textPaint.textSize = w * 0.062f
                    layout = StaticLayout.Builder.obtain(text, 0, text.length, textPaint, targetWidth)
                        .setAlignment(Layout.Alignment.ALIGN_CENTER)
                        .setIncludePad(false)
                        .build()
                    lastText = text
                    lastWidth = targetWidth
                }
                layout?.let { sl ->
                    val y = h * prefs.lycHeightFraction.value
                    canvas.save()
                    canvas.translate((w - targetWidth) / 2f, y - sl.height / 2f)
                    sl.draw(canvas)
                    canvas.restore()
                }
            }
        }
    }

    private fun drawRain(canvas: Canvas, width: Float, height: Float, now: Long) {
        val seconds = now / 1000.0
        paint.shader = null
        paint.strokeCap = Paint.Cap.ROUND
        for (i in particleX.indices) {
            val depth = particleDepth[i]
            val speed = 0.28f + depth * 0.45f
            val progress = ((particleY[i] + seconds * speed) % 1.0).toFloat()
            val y = progress * (height + height * 0.05f) - height * 0.025f
            val x = ((particleX[i] + seconds * 0.025) % 1.0).toFloat() * (width + 30f) - 15f
            val length = height * (0.009f + depth * 0.018f)
            paint.color = Color.argb((70 + depth * 110).toInt(), 196, 220, 239)
            paint.strokeWidth = max(1f, width * (0.001f + depth * 0.0012f))
            canvas.drawLine(x, y, x - length * 0.22f, y + length, paint)
        }
    }

    private fun drawSnow(canvas: Canvas, width: Float, height: Float, now: Long) {
        val seconds = now / 1000.0
        paint.shader = null
        for (i in 0 until 65) {
            val depth = particleDepth[i]
            val y = ((particleY[i] + seconds * (0.025 + depth * 0.035)) % 1.0).toFloat() * (height + 20f) - 10f
            val x = particleX[i] * width + sin(seconds * 0.7 + i).toFloat() * width * 0.035f
            paint.color = Color.argb((100 + depth * 120).toInt(), 231, 240, 246)
            canvas.drawCircle(x, y, width * (0.002f + depth * 0.0035f), paint)
        }
    }

    private fun drawGlow(canvas: Canvas, width: Float, height: Float, phase: Double, color: Int) {
        val bright = Color.rgb(
            max(45, Color.red(color)),
            max(65, Color.green(color)),
            max(55, Color.blue(color))
        )
        if (glow == null || glowColor != bright || glowHeight != height.toInt()) {
            glow = RadialGradient(0f, 0f, height * 0.7f, bright, Color.TRANSPARENT, Shader.TileMode.CLAMP)
            glowColor = bright
            glowHeight = height.toInt()
        }
        glowTransform.setTranslate(width * (0.5f + sin(phase).toFloat() * 0.2f), height * 0.57f)
        glow?.setLocalMatrix(glowTransform)
        paint.color = Color.WHITE
        paint.shader = glow
        paint.alpha = 85
        canvas.drawRect(0f, 0f, width, height, paint)
        paint.shader = null
        paint.color = 0x50C5F4D9
        for (i in 0 until 22) {
            val x = particleX[i] * width
            val y = height * ((particleY[i] + phase.toFloat() * 0.006f) % 1f)
            canvas.drawCircle(x, y, 1.2f + (i % 3), paint)
        }
    }
}
