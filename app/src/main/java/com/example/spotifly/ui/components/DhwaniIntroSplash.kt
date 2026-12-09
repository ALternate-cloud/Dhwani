package com.example.spotifly.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.spotifly.R
import com.example.spotifly.theme.LocalReduceMotion
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class BokehOrb(
    val startX: Float,
    val startY: Float,
    val radiusDp: Float,
    val color: Color,
    val driftAngle: Float,
    val driftSpeed: Float,
    val phase: Float,
    val haloScale: Float
)

/**
 * Cold-start opening animation matching the deep cosmic bokeh aesthetic:
 * starts seamlessly from #02030F (zero white flash), spawns glowing orange,
 * red, cyan, blue, and violet bokeh orbs that shimmer and converge as the
 * ribbons-only logo emerges and performs a musical beat gesture before revealing Home.
 */
@Composable
fun DhwaniIntroSplash(
    accentColor: Color,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val density = LocalDensity.current.density

    val bokehOrbs = remember {
        listOf(
            BokehOrb(0.30f, 0.35f, 7f, Color(0xFF1CE8FF), 0.7f, 0.08f, 0.0f, 5.2f),
            BokehOrb(0.08f, 0.40f, 6f, Color(0xFFE62219), 0.3f, 0.06f, 0.8f, 3.0f),
            BokehOrb(0.07f, 0.54f, 7f, Color(0xFFFF981A), -0.4f, 0.07f, 1.4f, 4.0f),
            BokehOrb(0.82f, 0.49f, 5.5f, Color(0xFFFF521B), 2.5f, 0.06f, 2.1f, 3.4f),
            BokehOrb(0.79f, 0.72f, 9f, Color(0xFF1E88FF), -2.2f, 0.07f, 0.6f, 4.6f),
            BokehOrb(0.72f, 0.83f, 7f, Color(0xFF1A3A7A), -1.8f, 0.05f, 1.9f, 2.6f),
            BokehOrb(0.80f, 0.89f, 6.5f, Color(0xFF5D2D7A), -2.4f, 0.05f, 2.7f, 2.8f),
            BokehOrb(0.58f, 0.47f, 3f, Color(0xFFB56CFF), 1.6f, 0.05f, 1.1f, 4.5f),
            BokehOrb(0.22f, 0.80f, 18f, Color(0xFF230A18), -0.9f, 0.03f, 0.3f, 1.8f),
            BokehOrb(0.92f, 0.66f, 14f, Color(0xFF220A22), 2.9f, 0.03f, 2.4f, 1.8f),
            BokehOrb(0.35f, 0.77f, 2.5f, Color(0xFFFF2B2B), -1.1f, 0.09f, 1.7f, 3.2f),
            BokehOrb(0.76f, 0.59f, 3f, Color(0xFF27B3FF), 2.8f, 0.08f, 0.5f, 3.5f),
            BokehOrb(0.91f, 0.28f, 2.5f, Color(0xFF8338EC), 2.1f, 0.07f, 2.9f, 3.0f),
            BokehOrb(0.80f, 0.10f, 5f, Color(0xFF0E2A5C), 1.9f, 0.04f, 1.2f, 2.5f),
            BokehOrb(0.10f, 0.14f, 6f, Color(0xFF1E1A33), 0.5f, 0.04f, 0.9f, 2.2f),
            BokehOrb(0.47f, 0.29f, 5f, Color(0xFFFF7A2F), 1.1f, 0.06f, 1.5f, 3.8f),
            BokehOrb(0.64f, 0.34f, 4f, Color(0xFF2FE6FF), 2.0f, 0.07f, 2.2f, 4.2f)
        )
    }

    val bokehProgress = remember { Animatable(0f) }
    val logoReveal = remember { Animatable(0f) }
    val gestureProgress = remember { Animatable(0f) }
    val exitAlpha = remember { Animatable(1f) }
    val exitScale = remember { Animatable(1f) }

    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            bokehProgress.snapTo(0.5f)
            logoReveal.snapTo(1f)
            delay(350L)
            exitAlpha.animateTo(0f, tween(220))
            onFinished()
            return@LaunchedEffect
        }

        val bokehJob = launch {
            bokehProgress.animateTo(1f, tween(durationMillis = 1650, easing = LinearEasing))
        }
        delay(220L)
        logoReveal.animateTo(1f, tween(durationMillis = 460, easing = FastOutSlowInEasing))
        gestureProgress.animateTo(1f, tween(durationMillis = 980, easing = FastOutSlowInEasing))
        bokehJob.join()

        val fadeJob = launch {
            exitAlpha.animateTo(0f, tween(durationMillis = 320, easing = FastOutSlowInEasing))
        }
        val zoomJob = launch {
            exitScale.animateTo(1.12f, tween(durationMillis = 320, easing = FastOutSlowInEasing))
        }
        fadeJob.join()
        zoomJob.join()
        onFinished()
    }

    val bp = bokehProgress.value
    val lr = logoReveal.value
    val gp = gestureProgress.value

    val beatWave = sin(gp * 2.0 * PI).toFloat()
    val doubleWave = sin(gp * 4.0 * PI).toFloat()
    val bounceY = -10f * kotlin.math.abs(beatWave)
    val tiltZ = -5.5f * beatWave
    val tiltY = 12f * beatWave
    val pulseScaleX = 1f + 0.04f * doubleWave
    val pulseScaleY = 1f - 0.03f * doubleWave
    val entryScale = 0.72f + 0.28f * lr

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = exitAlpha.value
                scaleX = exitScale.value
                scaleY = exitScale.value
            }
            .background(Color(0xFF02030F))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinished
            ),
        contentAlignment = Alignment.Center
    ) {
        // Cosmic bokeh particle field + deep glow halos
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val center = Offset(w / 2f, h * 0.48f)

            // Deep central blue/orange/cyan ambient bloom behind ribbons
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF102A66).copy(alpha = 0.42f * (0.4f + 0.6f * lr)),
                        Color(0xFF07112E).copy(alpha = 0.28f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.38f, h * 0.34f),
                    radius = w * 0.55f
                ),
                radius = w * 0.55f,
                center = Offset(w * 0.38f, h * 0.34f)
            )

            if (lr > 0.1f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFF6D2E).copy(alpha = 0.14f * lr),
                            Color.Transparent
                        ),
                        center = Offset(center.x - w * 0.12f, center.y),
                        radius = w * 0.34f
                    ),
                    radius = w * 0.34f,
                    center = Offset(center.x - w * 0.12f, center.y)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.16f * lr),
                            Color.Transparent
                        ),
                        center = Offset(center.x + w * 0.12f, center.y),
                        radius = w * 0.34f
                    ),
                    radius = w * 0.34f,
                    center = Offset(center.x + w * 0.12f, center.y)
                )
            }

            // Floating bokeh orbs matching the cosmic particle reference
            bokehOrbs.forEach { orb ->
                val dx = cos(orb.driftAngle) * orb.driftSpeed * bp
                val dy = sin(orb.driftAngle) * orb.driftSpeed * bp
                val cx = (orb.startX + dx) * w
                val cy = (orb.startY + dy) * h
                val twinkle = 0.65f + 0.35f * sin(bp * 2.0 * PI + orb.phase).toFloat()
                val rPx = orb.radiusDp.dp.toPx()
                val haloR = rPx * orb.haloScale

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            orb.color.copy(alpha = 0.45f * twinkle),
                            orb.color.copy(alpha = 0.12f * twinkle),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy),
                        radius = haloR
                    ),
                    radius = haloR,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = orb.color.copy(alpha = 0.92f * twinkle),
                    radius = rPx,
                    center = Offset(cx, cy)
                )
            }
        }

        // Ribbons-only logo emerging from the bokeh particles with musical gesture
        Image(
            painter = painterResource(id = R.drawable.dhwani_logo),
            contentDescription = "Dhwani ribbons logo",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(220.dp)
                .graphicsLayer {
                    cameraDistance = 12f * density
                    alpha = lr
                    scaleX = entryScale * pulseScaleX
                    scaleY = entryScale * pulseScaleY
                    translationY = bounceY * density
                    rotationX = (1f - lr) * 14f
                    rotationY = tiltY
                    rotationZ = tiltZ
                }
        )
    }
}
