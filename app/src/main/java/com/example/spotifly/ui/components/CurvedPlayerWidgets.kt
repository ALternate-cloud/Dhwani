package com.example.spotifly.ui.components

import android.graphics.Paint
import android.graphics.Path as AndroidPath
import android.graphics.RectF
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spotifly.model.RepeatMode as AppRepeatMode
import com.example.spotifly.model.Song
import com.example.spotifly.theme.Glassmorphism
import com.example.spotifly.theme.LocalLowPowerMode
import com.example.spotifly.theme.LocalReduceMotion
import com.example.spotifly.theme.SpotifyGreen
import com.example.spotifly.theme.SpotifyGreenBright
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Filled Circular Deck Curved Player Console (v2.3.0):
 * - Single closed Path deck fill from curve to bottom-right/bottom-left corners (zero black triangles)
 * - Progress arc extended past both screen edges with glowing knob dot (1.3x on drag) & glow trail
 * - Interactive Dial on the deck's curved name band: dragging left/right rotates track names
 *   along the curve and snaps to select/play the centered track (exactly 2 names at rest, no track numbers)
 * - Heart + elapsed/total timestamp + thick accent segment centred under the arc
 * - Concentric Play/Pause centre anchor, flanked by Prev/Next on its centre line,
 *   Shuffle/Repeat on the UPPER diagonals (reference layout), all >=48dp touch targets
 * - Whole control group sits 20dp lower; bottom 56dp is a fenced queue-dial band
 *   with a >=64dp empty buffer below the play button so dial drags never hit controls
 */
@Composable
fun CurvedPlayerConsole(
    progress: Float,
    durationMs: Long,
    currentPositionMs: Long,
    isPlaying: Boolean,
    isBuffering: Boolean,
    isFavorite: Boolean,
    isShuffle: Boolean,
    repeatMode: AppRepeatMode,
    onSeekTo: (Long) -> Unit,
    onPlayPauseClick: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleRepeat: () -> Unit,
    onFavoriteClick: () -> Unit,
    accentColor: Color = SpotifyGreen,
    accentBright: Color = SpotifyGreenBright,
    deckColor: Color = Color(0xFF131D30),
    prevSongLabel: String? = null,
    nextSongLabel: String? = null,
    queue: List<Song> = emptyList(),
    currentIndex: Int = 0,
    onSelectQueueIndex: (Int) -> Unit = {},
    isActive: Boolean = true,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val lowPowerMode = LocalLowPowerMode.current
    val scope = rememberCoroutineScope()

    var isDraggingArc by remember { mutableStateOf(false) }
    var dragProgress by remember { mutableFloatStateOf(0f) }
    val effectiveProgress = if (isDraggingArc) dragProgress else progress.coerceIn(0f, 1f)

    // Dial rotation offset in track-step units (0f = at rest, >0 = dragged left toward next, <0 = dragged right toward prev)
    val dialDelta = remember { Animatable(0f) }
    LaunchedEffect(currentIndex) {
        dialDelta.snapTo(0f)
    }

    val knobScale by animateFloatAsState(
        targetValue = if (isDraggingArc) 1.3f else 1.0f,
        animationSpec = tween(durationMillis = if (reduceMotion) 80 else 140),
        label = "scrubKnobScale"
    )

    val likeScale by animateFloatAsState(
        targetValue = if (isFavorite) 1.12f else 1.0f,
        animationSpec = tween(durationMillis = if (reduceMotion) 100 else 180, easing = FastOutSlowInEasing),
        label = "likePop"
    )

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        // 1. Closed-Path Filled Circular Deck + Edge-to-Edge Progress Arc + Rotating Dial Curved Labels
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(durationMs) {
                    val radius = size.width * 0.78f
                    val centerX = size.width / 2f
                    val centerY = 14.dp.toPx() + radius
                    val halfSpan = (size.width / 2f + 12f).coerceAtMost(radius * 0.99f)
                    val edgeAngleDeg = Math.toDegrees(asin((halfSpan / radius).toDouble())).toFloat()
                    val arcStart = 270f - edgeAngleDeg
                    val arcSweep = 2f * edgeAngleDeg

                    fun updateFraction(touchX: Float, touchY: Float, commit: Boolean) {
                        val dx = (touchX - centerX).toDouble()
                        val dy = (touchY - centerY).toDouble()
                        var deg = Math.toDegrees(atan2(dy, dx)).toFloat()
                        if (deg < 0) deg += 360f
                        val fraction = ((deg - arcStart) / arcSweep).coerceIn(0f, 1f)
                        dragProgress = fraction
                        if (commit) {
                            onSeekTo((fraction * durationMs).toLong())
                        }
                    }

                    detectTapGestures { offset ->
                        val dx = offset.x - centerX
                        val dy = offset.y - centerY
                        val dist = sqrt(dx * dx + dy * dy)
                        if (abs(dist - radius) <= 32.dp.toPx()) {
                            updateFraction(offset.x, offset.y, commit = true)
                        }
                    }
                }
                .pointerInput(durationMs) {
                    val radius = size.width * 0.78f
                    val centerX = size.width / 2f
                    val centerY = 14.dp.toPx() + radius
                    val halfSpan = (size.width / 2f + 12f).coerceAtMost(radius * 0.99f)
                    val edgeAngleDeg = Math.toDegrees(asin((halfSpan / radius).toDouble())).toFloat()
                    val arcStart = 270f - edgeAngleDeg
                    val arcSweep = 2f * edgeAngleDeg

                    fun updateFraction(touchX: Float, touchY: Float) {
                        val dx = (touchX - centerX).toDouble()
                        val dy = (touchY - centerY).toDouble()
                        var deg = Math.toDegrees(atan2(dy, dx)).toFloat()
                        if (deg < 0) deg += 360f
                        val fraction = ((deg - arcStart) / arcSweep).coerceIn(0f, 1f)
                        dragProgress = fraction
                        onSeekTo((fraction * durationMs).toLong())
                    }

                    detectDragGestures(
                        onDragStart = { offset ->
                            val dx = offset.x - centerX
                            val dy = offset.y - centerY
                            val dist = sqrt(dx * dx + dy * dy)
                            if (abs(dist - radius) <= 32.dp.toPx()) {
                                isDraggingArc = true
                                updateFraction(offset.x, offset.y)
                            }
                        },
                        onDragEnd = {
                            if (isDraggingArc) {
                                isDraggingArc = false
                                onSeekTo((dragProgress * durationMs).toLong())
                            }
                        },
                        onDragCancel = {
                            isDraggingArc = false
                        },
                        onDrag = { change, _ ->
                            if (isDraggingArc) {
                                change.consume()
                                updateFraction(change.position.x, change.position.y)
                            }
                        }
                    )
                }
        ) {
            val radius = size.width * 0.78f
            val centerX = size.width / 2f
            val centerY = 14.dp.toPx() + radius
            val halfSpan = (size.width / 2f + 12f).coerceAtMost(radius * 0.99f)
            val edgeAngleDeg = Math.toDegrees(asin((halfSpan / radius).toDouble())).toFloat()
            val arcStart = 270f - edgeAngleDeg
            val arcSweep = 2f * edgeAngleDeg

            val arcRect = Rect(centerX - radius, centerY - radius, centerX + radius, centerY + radius)
            val arcTopLeft = Offset(centerX - radius, centerY - radius)
            val arcSize = Size(radius * 2f, radius * 2f)

            // Single closed Path filling the entire area under the curve, corner to corner
            val deckPath = Path().apply {
                arcTo(
                    rect = arcRect,
                    startAngleDegrees = arcStart,
                    sweepAngleDegrees = arcSweep,
                    forceMoveTo = true
                )
                lineTo(size.width + 12f, size.height + 12f)
                lineTo(-12f, size.height + 12f)
                close()
            }
            drawPath(
                path = deckPath,
                brush = Brush.verticalGradient(colors = listOf(deckColor, deckColor))
            )

            // Tight radial glow hugging the centre play/pause button (playGlowCenterY = 232.dp, matches playCenterY below)
            val playGlowCenterY = 232.dp.toPx()
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentBright.copy(alpha = if (isPlaying) 0.34f else 0.16f),
                        accentColor.copy(alpha = if (isPlaying) 0.18f else 0.08f),
                        Color.Transparent
                    ),
                    center = Offset(centerX, playGlowCenterY),
                    radius = 150.dp.toPx()
                ),
                radius = 150.dp.toPx(),
                center = Offset(centerX, playGlowCenterY)
            )

            // Single outline ring just below the curved queue dial band (rotates gently during dial drag)
            val activeDelta = dialDelta.value
            rotate(degrees = -activeDelta * 14f, pivot = Offset(centerX, centerY)) {
                listOf(0.86f).forEach { factor ->
                    drawCircle(
                        color = Color(0x24FFFFFF),
                        radius = radius * factor,
                        center = Offset(centerX, centerY),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
            }

            // Unplayed remainder arc on deck's top edge (extended past both screen edges)
            drawArc(
                color = Color(0x38FFFFFF),
                startAngle = arcStart,
                sweepAngle = arcSweep,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
            )

            // Played portion arc (bright white-accent) + glow trail while scrubbing
            val playedSweep = arcSweep * effectiveProgress
            if (playedSweep > 0.4f) {
                if (isDraggingArc) {
                    val trailStart = arcStart + (playedSweep - 16f).coerceAtLeast(0f)
                    val trailSweep = playedSweep.coerceAtMost(16f)
                    drawArc(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, accentBright.copy(alpha = 0.55f))
                        ),
                        startAngle = trailStart,
                        sweepAngle = trailSweep,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                drawArc(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.92f), accentBright, accentColor)
                    ),
                    startAngle = arcStart,
                    sweepAngle = playedSweep,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Glowing knob dot at playhead (grows 1.3x when dragging)
            val currentAngleDeg = arcStart + playedSweep
            val currentAngleRad = Math.toRadians(currentAngleDeg.toDouble())
            val handleX = (centerX + radius * cos(currentAngleRad)).toFloat()
            val handleY = (centerY + radius * sin(currentAngleRad)).toFloat()

            drawCircle(
                color = accentBright.copy(alpha = if (isDraggingArc) 0.55f else 0.35f),
                radius = 12.dp.toPx() * knobScale,
                center = Offset(handleX, handleY)
            )
            drawCircle(
                color = accentColor.copy(alpha = 0.9f),
                radius = 7.dp.toPx() * knobScale,
                center = Offset(handleX, handleY)
            )
            drawCircle(
                color = Color.White,
                radius = 4.dp.toPx() * knobScale,
                center = Offset(handleX, handleY)
            )

            // Bold thick accent wedge hugging the top of the play button's outer ring
            val segRadius = 70.dp.toPx()
            drawArc(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        accentColor,
                        accentBright,
                        accentColor
                    )
                ),
                startAngle = 243f,
                sweepAngle = 54f,
                useCenter = false,
                topLeft = Offset(centerX - segRadius, playGlowCenterY - segRadius),
                size = Size(segRadius * 2f, segRadius * 2f),
                style = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Butt)
            )

            // Curved dial band labels along the inside of the deck curve
            val labelRadius = radius - 22.dp.toPx()
            val labelRect = RectF(
                centerX - labelRadius,
                centerY - labelRadius,
                centerX + labelRadius,
                centerY + labelRadius
            )
            val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 11.5.sp.toPx()
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            }

            if (abs(activeDelta) <= 0.02f || queue.isEmpty()) {
                // At rest: strictly two curved neighbour names (prev on left, next on right), no track numbers
                textPaint.color = Color(0x99FFFFFF).toArgb()
                if (!prevSongLabel.isNullOrBlank()) {
                    val leftSweepDeg = 20f
                    val maxArcPx = (labelRadius * Math.toRadians(leftSweepDeg.toDouble())).toFloat()
                    val truncated = TextUtils.ellipsize(
                        prevSongLabel, textPaint, maxArcPx, TextUtils.TruncateAt.END
                    ).toString()
                    val leftPath = AndroidPath().apply { addArc(labelRect, 232f, leftSweepDeg) }
                    drawIntoCanvas { canvas ->
                        textPaint.textAlign = Paint.Align.LEFT
                        canvas.nativeCanvas.drawTextOnPath(truncated, leftPath, 0f, 0f, textPaint)
                    }
                }
                if (!nextSongLabel.isNullOrBlank()) {
                    val rightSweepDeg = 20f
                    val maxArcPx = (labelRadius * Math.toRadians(rightSweepDeg.toDouble())).toFloat()
                    val truncated = TextUtils.ellipsize(
                        nextSongLabel, textPaint, maxArcPx, TextUtils.TruncateAt.END
                    ).toString()
                    val rightPath = AndroidPath().apply { addArc(labelRect, 288f, rightSweepDeg) }
                    drawIntoCanvas { canvas ->
                        textPaint.textAlign = Paint.Align.RIGHT
                        canvas.nativeCanvas.drawTextOnPath(truncated, rightPath, 0f, 0f, textPaint)
                    }
                }
            } else {
                // During dial drag: nearby queue track names rotate smoothly along the curve
                val minIdx = (currentIndex - 2).coerceAtLeast(0)
                val maxIdx = (currentIndex + 2).coerceAtMost(queue.lastIndex)
                for (i in minIdx..maxIdx) {
                    val rel = (i - currentIndex) - activeDelta
                    if (rel < -1.55f || rel > 1.55f) continue
                    val centerAngle = 270f + rel * 28f
                    val sweepDeg = 20f
                    val startAngle = centerAngle - sweepDeg / 2f
                    val proximity = (1f - abs(rel) * 0.45f).coerceIn(0.35f, 1f)
                    val isSnappingCenter = abs(rel) < 0.35f
                    textPaint.color = if (isSnappingCenter) {
                        Color.White.toArgb()
                    } else {
                        Color.White.copy(alpha = 0.70f * proximity).toArgb()
                    }
                    textPaint.typeface = Typeface.create(
                        Typeface.DEFAULT,
                        if (isSnappingCenter) Typeface.BOLD else Typeface.NORMAL
                    )
                    val label = "${queue[i].title} • ${queue[i].artist}"
                    val maxArcPx = (labelRadius * Math.toRadians(sweepDeg.toDouble())).toFloat()
                    val truncated = TextUtils.ellipsize(
                        label, textPaint, maxArcPx, TextUtils.TruncateAt.END
                    ).toString()
                    val arcPath = AndroidPath().apply { addArc(labelRect, startAngle, sweepDeg) }
                    drawIntoCanvas { canvas ->
                        textPaint.textAlign = Paint.Align.CENTER
                        canvas.nativeCanvas.drawTextOnPath(truncated, arcPath, 0f, 0f, textPaint)
                    }
                }
            }
        }

        // Shared queue-dial behaviour for BOTH drag zones (bottom band + curved name band).
        // Works even when the caller passes no queue list: then a full step skips prev/next.
        val dialMinDelta: () -> Float = {
            if (queue.size > 1) -currentIndex.coerceAtMost(2).toFloat() else -1f
        }
        val dialMaxDelta: () -> Float = {
            if (queue.size > 1) (queue.lastIndex - currentIndex).coerceAtLeast(0).coerceAtMost(2).toFloat() else 1f
        }
        val settleDial: () -> Unit = {
            scope.launch {
                val snapped = dialDelta.value.roundToInt()
                    .coerceIn(dialMinDelta().toInt(), dialMaxDelta().toInt())
                dialDelta.animateTo(
                    snapped.toFloat(),
                    tween(durationMillis = if (reduceMotion) 80 else 220, easing = FastOutSlowInEasing)
                )
                if (snapped != 0) {
                    if (queue.size > 1) {
                        onSelectQueueIndex((currentIndex + snapped).coerceIn(0, queue.lastIndex))
                    } else if (snapped > 0) {
                        onSkipNext()
                    } else {
                        onSkipPrevious()
                    }
                }
                dialDelta.snapTo(0f)
            }
        }
        val cancelDial: () -> Unit = {
            scope.launch {
                dialDelta.animateTo(0f, tween(durationMillis = if (reduceMotion) 80 else 180))
            }
        }
        fun applyDialDrag(dragAmount: Float, stepPx: Float) {
            val next = (dialDelta.value - dragAmount / stepPx).coerceIn(dialMinDelta(), dialMaxDelta())
            scope.launch { dialDelta.snapTo(next) }
        }

        // Reserved Bottom Queue Dial Band (56.dp at bottom, separated by a 64.dp empty buffer gap below the play button)
        // Only drags that START inside this bottom band rotate the dial.
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(56.dp)
                .pointerInput(queue.size, currentIndex) {
                    detectHorizontalDragGestures(
                        onDragEnd = settleDial,
                        onDragCancel = cancelDial,
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            applyDialDrag(dragAmount, 135.dp.toPx())
                        }
                    )
                }
        ) {
            // Small handle pill marking the dial band as its own separate zone
            Box(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0x59FFFFFF))
            )
        }

        // Invisible >=48dp touch targets over left/right curved neighbour labels
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 42.dp, start = 8.dp, end = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(width = 104.dp, height = 56.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .clickable(enabled = !prevSongLabel.isNullOrBlank(), onClick = onSkipPrevious)
            )
            Box(
                modifier = Modifier
                    .size(width = 104.dp, height = 56.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .clickable(enabled = !nextSongLabel.isNullOrBlank(), onClick = onSkipNext)
            )
        }

        // Curved Name-Band Dial Zone: dragging left/right ON the curved prev/next names
        // rotates the dial too (this is where a user naturally grabs it). Taps still
        // fall through to the skip targets underneath; only horizontal drags are taken.
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(top = 40.dp)
                .height(64.dp)
                .pointerInput(queue.size, currentIndex) {
                    detectHorizontalDragGestures(
                        onDragEnd = settleDial,
                        onDragCancel = cancelDial,
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            applyDialDrag(dragAmount, 135.dp.toPx())
                        }
                    )
                }
        )

        // 2. Reference clock-face layout, group lowered 20dp (playCenterY = 232.dp)
        // Shuffle/Repeat sit on the UPPER diagonals, so nothing hangs below the play
        // button: play bottom = 292.dp, dial band top = 348.dp (at 404.dp console
        // height) -> a 56.dp empty buffer keeps dial drags away from the controls.
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val halfW = maxWidth / 2
            val playCenterY = 232.dp
            val softWhite = Color(0xCCFFFFFF)

            // Centre Line: Heart (centre y = 84.dp, touch 60..108.dp)
            Box(
                modifier = Modifier
                    .offset(x = halfW - 24.dp, y = 60.dp)
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onFavoriteClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (isFavorite) accentBright else softWhite,
                    modifier = Modifier
                        .size(20.dp)
                        .scale(likeScale)
                )
            }

            // Centre Line: Plain Text Time Readout (y = 114.dp) — NO pill, NO background chip
            val displayMs = if (isDraggingArc) (dragProgress * durationMs).toLong() else currentPositionMs
            val currentSec = (displayMs / 1000).coerceAtLeast(0)
            val totalSec = (durationMs / 1000).coerceAtLeast(0)
            val timeString = "%d:%02d / %d:%02d".format(
                currentSec / 60, currentSec % 60,
                totalSec / 60, totalSec % 60
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 114.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = timeString,
                    color = Color(0xB3FFFFFF),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.6.sp
                )
            }

            // Glass pill bar behind Prev / Play / Next (reference bar): soft fill + thin border.
            // The 120.dp play button is taller than the 78.dp bar, so it bulges out of the
            // bar top and bottom exactly like the reference's centre bulge.
            val barWidth = 312.dp
            val barHeight = 78.dp
            Box(
                modifier = Modifier
                    .offset(x = halfW - barWidth / 2, y = playCenterY - barHeight / 2)
                    .size(width = barWidth, height = barHeight)
                    .clip(RoundedCornerShape(barHeight / 2))
                    .background(Color(0x14FFFFFF))
                    .border(1.5.dp, Color(0x2EFFFFFF), RoundedCornerShape(barHeight / 2))
            )

            // Centre: Concentric Play/Pause Button with Tight Album-Art Aura
            val playSize = 120.dp
            CurvedNeonPlayButton(
                isPlaying = isPlaying,
                isBuffering = isBuffering,
                onClick = onPlayPauseClick,
                accentColor = accentColor,
                accentBright = accentBright,
                isBreathingEnabled = isActive && isPlaying && !reduceMotion && !lowPowerMode,
                size = playSize,
                modifier = Modifier.offset(x = halfW - playSize / 2, y = playCenterY - playSize / 2)
            )

            // Horizontal Midline Left: Previous (bare icon inside the pill bar, EXACT same Y as playCenterY, dx = -112.dp)
            Box(
                modifier = Modifier
                    .offset(x = halfW - 124.dp - 24.dp, y = playCenterY - 24.dp)
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onSkipPrevious),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.SkipPrevious,
                    contentDescription = "Previous",
                    tint = softWhite,
                    modifier = Modifier.size(26.dp)
                )
            }

            // Horizontal Midline Right: Next (bare icon inside the pill bar, EXACT same Y as playCenterY, dx = +112.dp)
            Box(
                modifier = Modifier
                    .offset(x = halfW + 124.dp - 24.dp, y = playCenterY - 24.dp)
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onSkipNext),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.SkipNext,
                    contentDescription = "Next",
                    tint = softWhite,
                    modifier = Modifier.size(26.dp)
                )
            }

            // Upper-Left Diagonal: Shuffle (glass disc with circled border, ABOVE Prev/Next line at dx = -104.dp, dy = -68.dp) — reference layout
            Box(
                modifier = Modifier
                    .offset(x = halfW - 104.dp - 24.dp, y = playCenterY - 68.dp - 24.dp)
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0x1AFFFFFF))
                    .border(1.5.dp, Color(0x59FFFFFF), CircleShape)
                    .clickable(onClick = onToggleShuffle),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Shuffle,
                    contentDescription = "Shuffle",
                    tint = if (isShuffle) accentBright else Color(0xBFFFFFFF),
                    modifier = Modifier.size(19.dp)
                )
            }

            // Upper-Right Diagonal: Repeat (glass disc with circled border, ABOVE Prev/Next line at dx = +104.dp, dy = -68.dp) — reference layout
            val isRepeatActive = repeatMode != AppRepeatMode.OFF
            val repeatIcon = if (repeatMode == AppRepeatMode.ONE) Icons.Default.RepeatOne else Icons.Default.Repeat
            Box(
                modifier = Modifier
                    .offset(x = halfW + 104.dp - 24.dp, y = playCenterY - 68.dp - 24.dp)
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0x1AFFFFFF))
                    .border(1.5.dp, Color(0x59FFFFFF), CircleShape)
                    .clickable(onClick = onToggleRepeat),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = repeatIcon,
                    contentDescription = "Repeat",
                    tint = if (isRepeatActive) accentBright else Color(0xBFFFFFFF),
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

/**
 * Concentric Neon Glowing Play/Pause Button with pre-rendered Album-Art Aura:
 * - While playing: soft glowing halo breathes calmly (~2s out, ~2s back) via opacity + scale only
 * - When paused or Reduce Motion ON: settles smoothly to a faint, still glow
 */
@Composable
fun CurvedNeonPlayButton(
    isPlaying: Boolean,
    isBuffering: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 80.dp,
    accentColor: Color = SpotifyGreen,
    accentBright: Color = SpotifyGreenBright,
    isBreathingEnabled: Boolean = isPlaying
) {
    val infiniteTransition = rememberInfiniteTransition(label = "curvedPlayAura")
    val loopAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "auraLoopAlpha"
    )
    val loopScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "auraLoopScale"
    )

    val settledAlpha by animateFloatAsState(
        targetValue = if (isPlaying) 0.55f else 0.22f,
        animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
        label = "auraSettledAlpha"
    )
    val settledScale by animateFloatAsState(
        targetValue = 1.0f,
        animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
        label = "auraSettledScale"
    )

    val activeAuraAlpha = if (isBreathingEnabled) loopAlpha else settledAlpha
    val activeAuraScale = if (isBreathingEnabled) loopScale else settledScale

    val outerRingSize = size
    val midRingSize = size * 0.86f
    val grooveSize = size * 0.72f
    val innerCircleSize = size * 0.62f
    val iconSize = size * 0.32f

    Box(
        modifier = modifier
            .size(size)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        // Pre-rendered tight radial halo hugging the button (only opacity + scale animated via graphicsLayer)
        Canvas(
            modifier = Modifier
                .size(size * 1.45f)
                .graphicsLayer {
                    scaleX = activeAuraScale
                    scaleY = activeAuraScale
                    alpha = activeAuraAlpha
                }
        ) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentBright.copy(alpha = 0.55f),
                        accentColor.copy(alpha = 0.25f),
                        Color.Transparent
                    )
                )
            )
        }

        // Outer dark ring with the ONE proper border: a 3.dp accent gradient ring — no extra rings
        Box(
            modifier = Modifier
                .size(outerRingSize)
                .clip(CircleShape)
                .background(Color(0xAA090A0D))
                .border(
                    width = 3.dp,
                    brush = Brush.sweepGradient(
                        colors = listOf(accentBright, accentColor, accentBright)
                    ),
                    shape = CircleShape
                )
        )

        Box(
            modifier = Modifier
                .size(grooveSize)
                .clip(CircleShape)
                .background(Color(0xCC0D0E12)),
            contentAlignment = Alignment.Center
        ) {
            if (isBuffering) {
                CircularProgressIndicator(
                    modifier = Modifier.size(iconSize),
                    color = accentColor,
                    strokeWidth = 2.5.dp
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(innerCircleSize)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = Color(0xFF0A0A0E),
                        modifier = Modifier.size(iconSize)
                    )
                }
            }
        }
    }
}