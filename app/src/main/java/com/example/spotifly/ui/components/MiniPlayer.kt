package com.example.spotifly.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.spotifly.model.PlaybackState
import com.example.spotifly.theme.DeepDescentTokens
import com.example.spotifly.theme.DefaultAccentTheme
import com.example.spotifly.theme.InterFontFamily
import com.example.spotifly.theme.LocalMotion3DEnabled
import com.example.spotifly.theme.LocalReduceMotion

/**
 * Deep Descent Mini-Player:
 * - 32dp pill with #081430 (95%) background, teal border, pre-rendered teal glow
 * - 44dp circular cover spinning as a 3D coin (rotationY 0->360, 8s linear, perspective ~300)
 *   with a 2dp dashed teal border
 * - 3 equaliser bars (3dp wide, 6-18dp, 1s loop, 0.3s stagger)
 */
@Composable
fun MiniPlayer(
    playbackState: PlaybackState,
    isFavorite: Boolean,
    onPlayPauseClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onClick: () -> Unit,
    liveAccent: Color = DefaultAccentTheme.primary,
    liveBright: Color = DefaultAccentTheme.bright,
    liveDeck: Color = Color(0xFF101420),
    isVisible: Boolean = true,
    modifier: Modifier = Modifier
) {
    val song = playbackState.currentSong ?: return
    val reduceMotion = LocalReduceMotion.current
    val motion3d = LocalMotion3DEnabled.current
    val density = LocalDensity.current.density

    val coinEnabled = !reduceMotion && motion3d
    val coinClockMs = rememberDeepDescentClockMs(isVisible = isVisible, enabled = coinEnabled)
    val coinRotY = if (coinEnabled) phaseFor(coinClockMs, periodMs = 8000) * 360f else 0f

    val likeScale = animateFloatAsState(
        targetValue = if (isFavorite) 1.15f else 1.0f,
        animationSpec = tween(durationMillis = if (reduceMotion) 80 else 180, easing = FastOutSlowInEasing),
        label = "miniLikeScale"
    ).value

    val pillShape = RoundedCornerShape(32.dp)
    val accentTeal = DeepDescentTokens.AccentTeal

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp)
            .drawBehind {
                drawRoundRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentTeal.copy(alpha = 0.25f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = size.maxDimension * 0.6f
                    ),
                    topLeft = Offset(-6.dp.toPx(), -6.dp.toPx()),
                    size = Size(size.width + 12.dp.toPx(), size.height + 12.dp.toPx()),
                    cornerRadius = CornerRadius(36.dp.toPx(), 36.dp.toPx())
                )
            }
            .clip(pillShape)
            .background(DeepDescentTokens.MiniPlayerBackground)
            .border(1.dp, DeepDescentTokens.AccentTeal.copy(alpha = 0.50f), pillShape)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .padding(start = 10.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 3D spinning coin cover with 2dp dashed teal border
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .graphicsLayer {
                        rotationY = coinRotY
                        cameraDistance = 6f * density
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(2.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(Color(0xFF6FC3A3), Color(0xFF1E4D4A)))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (!song.artworkUrl.isNullOrEmpty()) {
                        AsyncImage(
                            model = song.artworkUrl,
                            contentDescription = song.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = DeepDescentTokens.TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = accentTeal,
                        style = Stroke(
                            width = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Title & Artist
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    fontFamily = InterFontFamily,
                    color = DeepDescentTokens.TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = song.artist,
                    fontFamily = InterFontFamily,
                    color = DeepDescentTokens.TextSubtext,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // 3 equaliser bars (3dp wide, 6-18dp, 1s loop, 0.3s stagger)
            DeepDescentEqBars(
                isPlaying = playbackState.isPlaying && !playbackState.isBuffering,
                isVisible = isVisible,
                color = DeepDescentTokens.AccentTeal,
                modifier = Modifier.padding(end = 6.dp)
            )

            // Like Button
            IconButton(
                onClick = onFavoriteClick,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (isFavorite) DeepDescentTokens.AccentViolet else DeepDescentTokens.ChipText,
                    modifier = Modifier
                        .size(22.dp)
                        .scale(likeScale)
                )
            }

            // Play / Pause Button
            IconButton(
                onClick = onPlayPauseClick,
                modifier = Modifier.size(38.dp)
            ) {
                if (playbackState.isBuffering) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = DeepDescentTokens.AccentTeal,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = if (playbackState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (playbackState.isPlaying) "Pause" else "Play",
                        tint = DeepDescentTokens.TextPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }

        // Progress bar at the bottom
        LinearProgressIndicator(
            progress = { playbackState.progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp),
            color = DeepDescentTokens.AccentTeal,
            trackColor = Color(0x1EFFFFFF),
            strokeCap = StrokeCap.Round
        )
    }
}
