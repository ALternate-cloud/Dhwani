package com.example.spotifly.ui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spotifly.theme.DeepDescentTokens
import com.example.spotifly.theme.InterFontFamily
import com.example.spotifly.theme.LocalAudioReactiveEnergy
import com.example.spotifly.theme.LocalMotion3DEnabled
import com.example.spotifly.theme.LocalReduceMotion
import kotlin.math.PI
import kotlin.math.tan

val DeepDescentEaseInOut = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)
val DeepDescentEaseOut = CubicBezierEasing(0f, 0f, 0.58f, 1f)

/**
 * Shared frame-synced elapsed millisecond clock that:
 * - Freezes at 0ms when [enabled] is false (Reduce Motion / 3D motion off)
 * - Pauses when [isVisible] is false (off-screen tab or covered by modal)
 */
@Composable
fun rememberDeepDescentClockMs(
    isVisible: Boolean,
    enabled: Boolean = true
): Long {
    var elapsedMs by remember { mutableLongStateOf(0L) }
    val shouldRun = isVisible && enabled
    LaunchedEffect(shouldRun) {
        if (!shouldRun) {
            if (!enabled) elapsedMs = 0L
            return@LaunchedEffect
        }
        var lastNanos = -1L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos >= 0L) {
                    val deltaMs = ((frameNanos - lastNanos) / 1_000_000L).coerceIn(0L, 100L)
                    elapsedMs += deltaMs
                }
                lastNanos = frameNanos
            }
        }
    }
    return if (enabled) elapsedMs else 0L
}

fun phaseFor(clockMs: Long, periodMs: Int, delayMs: Int = 0): Float {
    if (periodMs <= 0) return 0f
    val shifted = (clockMs + delayMs.toLong()) % periodMs.toLong()
    return shifted.toFloat() / periodMs.toFloat()
}

fun pingPongEased(clockMs: Long, periodMs: Int, delayMs: Int = 0): Float {
    val p = phaseFor(clockMs, periodMs, delayMs)
    val tri = if (p < 0.5f) p * 2f else (1f - p) * 2f
    return DeepDescentEaseInOut.transform(tri)
}

/**
 * Diagonal sunlight rays at 105 degrees, 16dp white at 8-9% then 36dp clear,
 * shifting 104dp sideways over 9s linear, fading out downward.
 */
@Composable
fun DeepDescentRays(
    modifier: Modifier = Modifier,
    height: Dp = 560.dp,
    alpha: Float = 0.085f,
    isVisible: Boolean = true
) {
    val reduceMotion = LocalReduceMotion.current
    val clockMs = rememberDeepDescentClockMs(isVisible = isVisible, enabled = !reduceMotion)
    val phase = phaseFor(clockMs, periodMs = 9000)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val stripeWidthPx = 16.dp.toPx()
        val periodPx = 52.dp.toPx() // 16dp stripe + 36dp clear
        val shiftPx = phase * 104.dp.toPx() // 2 periods over 9s
        // 105 deg in CSS linear-gradient is 15 deg tilt from vertical
        val dx = size.height * tan(15.0 * PI / 180.0).toFloat()

        val verticalFadeBrush = Brush.verticalGradient(
            0.0f to Color.White.copy(alpha = alpha),
            0.7f to Color.White.copy(alpha = alpha * 0.35f),
            1.0f to Color.Transparent
        )

        val startX = -dx - periodPx * 2f + (shiftPx % periodPx)
        val endX = size.width + dx + periodPx
        var x = startX
        val path = Path()
        while (x < endX) {
            path.reset()
            path.moveTo(x, 0f)
            path.lineTo(x + stripeWidthPx, 0f)
            path.lineTo(x + stripeWidthPx - dx, size.height)
            path.lineTo(x - dx, size.height)
            path.close()
            drawPath(path = path, brush = verticalFadeBrush)
            x += periodPx
        }
    }
}

@Immutable
data class BubbleSpec(
    val xFraction: Float,
    val startYDp: Float,
    val sizeDp: Float,
    val delayMs: Int,
    val riseDp: Float = 700f
)

val DefaultHomeBubbles = listOf(
    BubbleSpec(0.08f, 300f, 10f, 0, 700f),
    BubbleSpec(0.87f, 500f, 14f, 3000, 700f),
    BubbleSpec(0.15f, 900f, 8f, 5000, 700f),
    BubbleSpec(0.80f, 1300f, 12f, 7000, 700f),
    BubbleSpec(0.05f, 1700f, 16f, 2000, 700f),
    BubbleSpec(0.90f, 2000f, 9f, 9000, 700f),
    BubbleSpec(0.31f, 2300f, 12f, 4000, 700f),
    BubbleSpec(0.72f, 2600f, 10f, 6000, 700f)
)

val DefaultScreenBubbles = listOf(
    BubbleSpec(0.08f, 700f, 10f, 0, 600f),
    BubbleSpec(0.87f, 760f, 14f, 3000, 600f),
    BubbleSpec(0.18f, 820f, 8f, 5000, 600f),
    BubbleSpec(0.77f, 840f, 12f, 7000, 600f)
)

/**
 * Rising bubbles: 8-16dp circles, 1.5dp border rgba(190,240,255,.7),
 * fill rgba(190,240,255,.12), rise 600-700dp in 12s linear,
 * opacity 0 -> 0.8 at 10% -> 0 at end.
 */
@Composable
fun DeepDescentBubbles(
    modifier: Modifier = Modifier,
    bubbles: List<BubbleSpec> = DefaultScreenBubbles,
    isVisible: Boolean = true
) {
    val reduceMotion = LocalReduceMotion.current
    val clockMs = rememberDeepDescentClockMs(isVisible = isVisible, enabled = !reduceMotion)

    Canvas(modifier = modifier.fillMaxSize()) {
        val strokeWidthPx = 1.5.dp.toPx()
        val strokeStyle = Stroke(width = strokeWidthPx)

        for (b in bubbles) {
            val p = phaseFor(clockMs, periodMs = 12000, delayMs = b.delayMs)
            val alpha = when {
                p < 0.10f -> (p / 0.10f) * 0.8f
                else -> ((1f - p) / 0.90f) * 0.8f
            }.coerceIn(0f, 0.8f)
            if (alpha <= 0.01f) continue

            val radius = (b.sizeDp.dp.toPx()) / 2f
            val cx = size.width * b.xFraction + radius
            val cy = b.startYDp.dp.toPx() - (p * b.riseDp.dp.toPx()) + radius
            if (cy < -radius * 2 || cy > size.height + radius * 2) continue

            drawCircle(
                color = DeepDescentTokens.BubbleFill.copy(alpha = 0.12f * (alpha / 0.8f)),
                radius = radius,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = DeepDescentTokens.BubbleBorder.copy(alpha = 0.70f * (alpha / 0.8f)),
                radius = radius,
                center = Offset(cx, cy),
                style = strokeStyle
            )
        }
    }
}

/**
 * Bob 3D animation: 5s ease-in-out reverse loop.
 * translateY 0 -> -8dp, scale 1 -> 1.045f, rotationY -7deg -> +7deg, perspective ~600.
 */
fun Modifier.deepDescentBob(
    index: Int = 0,
    isVisible: Boolean = true,
    durationMs: Int = 5000,
    delayStepMs: Int = 700,
    yDeltaDp: Float = 8f
): Modifier = composed {
    val reduceMotion = LocalReduceMotion.current
    val motion3d = LocalMotion3DEnabled.current
    val enabled = !reduceMotion && motion3d
    val clockMs = rememberDeepDescentClockMs(isVisible = isVisible, enabled = enabled)
    val density = LocalDensity.current.density

    if (!enabled) {
        this
    } else {
        val t = pingPongEased(clockMs, periodMs = durationMs, delayMs = index * delayStepMs)
        val ty = -yDeltaDp * density * t
        val ry = -7f + 14f * t
        val sc = 1f + 0.045f * t
        this.graphicsLayer {
            translationY = ty
            rotationY = ry
            scaleX = sc
            scaleY = sc
            cameraDistance = 12f * density
        }
    }
}

/**
 * Swim 3D animation for list rows: 6s ease-in-out reverse loop.
 * translateX 0 -> 8dp, rotationY 0 -> -9deg, scale 1 -> 1.02f, perspective ~700.
 */
fun Modifier.deepDescentSwim(
    index: Int = 0,
    isVisible: Boolean = true,
    delayStepMs: Int = 1000
): Modifier = composed {
    val reduceMotion = LocalReduceMotion.current
    val motion3d = LocalMotion3DEnabled.current
    val enabled = !reduceMotion && motion3d
    val clockMs = rememberDeepDescentClockMs(isVisible = isVisible, enabled = enabled)
    val density = LocalDensity.current.density

    if (!enabled) {
        this
    } else {
        val t = pingPongEased(clockMs, periodMs = 6000, delayMs = index * delayStepMs)
        val tx = 8f * density * t
        val ry = -9f * t
        val sc = 1f + 0.02f * t
        this.graphicsLayer {
            translationX = tx
            rotationY = ry
            scaleX = sc
            scaleY = sc
            cameraDistance = 12f * density
        }
    }
}

/**
 * 5 warp rings behind the Home hero: 2dp teal outline, scale 0.2 -> 2.4 over 6s linear,
 * opacity 0 -> 0.6 at 15% -> 0, staggered 1.2s apart.
 */
@Composable
fun DeepDescentWarpRings(
    modifier: Modifier = Modifier,
    isVisible: Boolean = true
) {
    val reduceMotion = LocalReduceMotion.current
    val clockMs = rememberDeepDescentClockMs(isVisible = isVisible, enabled = !reduceMotion)
    val accentTeal = DeepDescentTokens.AccentTeal
    val reactiveBoost = LocalAudioReactiveEnergy.current

    Canvas(modifier = modifier) {
        val stroke = Stroke(width = (2f + reactiveBoost * 2.2f).dp.toPx())
        val baseW = 300.dp.toPx().coerceAtMost(size.width * 0.85f)
        val baseH = 260.dp.toPx().coerceAtMost(size.height * 0.85f)
        val cx = size.width / 2f
        val cy = size.height / 2f

        for (i in 0 until 5) {
            val p = phaseFor(clockMs, periodMs = 6000, delayMs = i * 1200)
            val alpha = when {
                p < 0.15f -> (p / 0.15f) * 0.6f
                else -> ((1f - p) / 0.85f) * 0.6f
            }.coerceIn(0f, 0.6f)
            if (alpha <= 0.01f) continue

            val scale = 0.2f + (2.2f + reactiveBoost * 0.35f) * p
            val w = baseW * scale
            val h = baseH * scale
            val r = (w.coerceAtMost(h)) / 2f
            drawRoundRect(
                color = accentTeal.copy(alpha = alpha),
                topLeft = Offset(cx - w / 2f, cy - h / 2f),
                size = Size(w, h),
                cornerRadius = CornerRadius(r, r),
                style = stroke
            )
        }
    }
}

/**
 * Play button with 2s ease-out expanding violet ripple ring (spread 0 -> 18dp, fading 70% -> 0%).
 */
@Composable
fun DeepDescentPlayButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 54.dp,
    iconSize: Dp = 22.dp,
    violetColor: Color = DeepDescentTokens.AccentViolet,
    isPlaying: Boolean = false,
    showRipple: Boolean = true,
    isVisible: Boolean = true
) {
    val reduceMotion = LocalReduceMotion.current
    val clockMs = rememberDeepDescentClockMs(
        isVisible = isVisible && showRipple,
        enabled = !reduceMotion && showRipple
    )
    val rippleP = if (showRipple && !reduceMotion) {
        DeepDescentEaseOut.transform(phaseFor(clockMs, periodMs = 2000))
    } else {
        0f
    }

    Box(
        modifier = modifier
            .size(size)
            .drawBehind {
                if (showRipple && !reduceMotion) {
                    val spreadPx = 18.dp.toPx() * rippleP
                    val alpha = 0.70f * (1f - rippleP)
                    if (alpha > 0.01f) {
                        drawCircle(
                            color = violetColor.copy(alpha = alpha),
                            radius = (this.size.minDimension / 2f) + spreadPx,
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                }
            }
            .clip(CircleShape)
            .background(violetColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
            contentDescription = if (isPlaying) "Pause" else "Play",
            tint = DeepDescentTokens.PlayIconDark,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Deep Descent pill chip: padding 8/16dp, 20dp radius, 1dp glass border.
 * Selected chip: teal text, teal border, teal fill at 20%, pre-rendered teal glow.
 */
@Composable
fun DeepDescentChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 16.dp,
    verticalPadding: Dp = 8.dp,
    fontSizeSp: Float = 14f,
    letterSpacingSp: Float = 0f
) {
    val shape = RoundedCornerShape(DeepDescentTokens.ChipRadius)
    val accentTeal = DeepDescentTokens.AccentTeal
    val chipGlow = DeepDescentTokens.ChipSelectedGlow
    val borderColor = if (selected) accentTeal else DeepDescentTokens.GlassBorder
    val bgColor = if (selected) DeepDescentTokens.ChipSelectedFill else DeepDescentTokens.GlassFill
    val textColor = if (selected) accentTeal else DeepDescentTokens.ChipText

    Box(
        modifier = modifier
            .then(
                if (selected) {
                    Modifier.drawBehind {
                        // Pre-rendered radial glow (no live blur)
                        drawRoundRect(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    chipGlow,
                                    Color.Transparent
                                ),
                                center = center,
                                radius = this.size.maxDimension * 0.75f
                            ),
                            topLeft = Offset(-6.dp.toPx(), -6.dp.toPx()),
                            size = Size(this.size.width + 12.dp.toPx(), this.size.height + 12.dp.toPx()),
                            cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx())
                        )
                    }
                } else Modifier
            )
            .clip(shape)
            .background(bgColor)
            .border(BorderStroke(1.dp, borderColor), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = fontSizeSp.sp,
            letterSpacing = letterSpacingSp.sp,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Section header with Space Grotesk 700 title on left and depth label at right.
 */
@Composable
fun DeepDescentSectionHeader(
    title: String,
    depthLabel: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Text(
            text = title,
            style = DeepDescentTokens.SectionTitleStyle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        Text(
            text = depthLabel.uppercase(),
            style = DeepDescentTokens.DepthLabelStyle,
            maxLines = 1
        )
    }
}

/**
 * 3 equaliser bars, 3dp wide, heights animating 6-18dp, 1s loop, each delayed 0.3s.
 */
@Composable
fun DeepDescentEqBars(
    modifier: Modifier = Modifier,
    isPlaying: Boolean = true,
    isVisible: Boolean = true,
    color: Color = DeepDescentTokens.AccentTeal
) {
    val reduceMotion = LocalReduceMotion.current
    val reactiveBoost = LocalAudioReactiveEnergy.current
    val clockMs = rememberDeepDescentClockMs(
        isVisible = isVisible && isPlaying,
        enabled = !reduceMotion && isPlaying
    )

    Row(
        modifier = modifier.height(20.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        val staticHeights = listOf(10f, 16f, 12f)
        for (i in 0 until 3) {
            val h = if (reduceMotion || !isPlaying) {
                if (reduceMotion) 6f else staticHeights[i]
            } else {
                val t = pingPongEased(clockMs, periodMs = 1000, delayMs = i * 300)
                (6f + 12f * t + reactiveBoost * 5f).coerceAtMost(20f)
            }
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(h.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color)
            )
        }
    }
}
