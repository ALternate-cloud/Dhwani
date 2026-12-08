package com.example.spotifly.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.GenericShape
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.spotifly.model.PlaybackState
import com.example.spotifly.theme.DefaultAccentTheme
import com.example.spotifly.theme.LocalReduceMotion
import com.example.spotifly.theme.SpotifyTextSecondary
import com.example.spotifly.theme.SpotifyWhite

/**
 * Curved Dock Mini-Player (v2.3.0):
 * - Wide pill whose top edge curves gently upward in the middle
 * - High-opacity dark glass surface so list text behind it never bleeds through
 * - Tinted with live album-art palette (600ms crossfade, Electric Blue fallback)
 * - Art left, title/artist centre, like + play right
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
    modifier: Modifier = Modifier
) {
    val song = playbackState.currentSong ?: return
    val reduceMotion = LocalReduceMotion.current
    val animMs = if (reduceMotion) 120 else 600

    val animatedAccent by animateColorAsState(
        targetValue = liveAccent,
        animationSpec = tween(durationMillis = animMs),
        label = "miniAccent"
    )
    val animatedBright by animateColorAsState(
        targetValue = liveBright,
        animationSpec = tween(durationMillis = animMs),
        label = "miniBright"
    )
    val animatedDeck by animateColorAsState(
        targetValue = liveDeck,
        animationSpec = tween(durationMillis = animMs),
        label = "miniDeck"
    )

    val likeScale by animateFloatAsState(
        targetValue = if (isFavorite) 1.15f else 1.0f,
        animationSpec = tween(durationMillis = if (reduceMotion) 80 else 180, easing = FastOutSlowInEasing),
        label = "miniLikeScale"
    )

    // Wide pill with a gentle upward curve in the middle of the top edge
    val curvedDockShape = remember {
        GenericShape { size, _ ->
            val w = size.width
            val h = size.height
            val corner = 26f.coerceAtMost(h * 0.42f)
            val archDip = 10f

            moveTo(0f, corner + archDip)
            quadraticTo(0f, archDip, corner, archDip)
            // Top edge curving gently up in the middle
            quadraticTo(w * 0.5f, -archDip * 0.6f, w - corner, archDip)
            quadraticTo(w, archDip, w, corner + archDip)
            lineTo(w, h - corner)
            quadraticTo(w, h, w - corner, h)
            lineTo(corner, h)
            quadraticTo(0f, h, 0f, h - corner)
            close()
        }
    }

    // 100% opaque glass brush so list text behind the dock never bleeds through
    val opaqueDockBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF161622),
            Color(0xFF101018).let { base ->
                Color(
                    red = (base.red * 0.7f + animatedDeck.red * 0.3f).coerceIn(0f, 1f),
                    green = (base.green * 0.7f + animatedDeck.green * 0.3f).coerceIn(0f, 1f),
                    blue = (base.blue * 0.7f + animatedDeck.blue * 0.3f).coerceIn(0f, 1f),
                    alpha = 1.0f
                )
            },
            Color(0xFF0A0A0E)
        )
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .shadow(24.dp, curvedDockShape, ambientColor = Color.Black, spotColor = animatedAccent.copy(alpha = 0.35f))
            .clip(curvedDockShape)
            .background(opaqueDockBrush)
            .border(1.dp, Color(0x38FFFFFF), curvedDockShape)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 10.dp, top = 11.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Circular disc artwork on the left
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF14141E))
                    .border(1.2.dp, animatedBright.copy(alpha = 0.45f), CircleShape),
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
                        tint = SpotifyTextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Title & Artist (centre)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    color = SpotifyWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = song.artist,
                    color = Color(0xB3FFFFFF),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (playbackState.isPlaying && !playbackState.isBuffering) {
                EqualizerBars(
                    color = animatedBright,
                    isPlaying = true,
                    maxHeight = 15.dp,
                    modifier = Modifier.padding(end = 4.dp)
                )
            }

            // Like Button (right)
            IconButton(
                onClick = onFavoriteClick,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (isFavorite) animatedBright else Color.White,
                    modifier = Modifier
                        .size(22.dp)
                        .scale(likeScale)
                )
            }

            // Play / Pause Button (right)
            IconButton(
                onClick = onPlayPauseClick,
                modifier = Modifier.size(42.dp)
            ) {
                if (playbackState.isBuffering) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = animatedBright,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = if (playbackState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (playbackState.isPlaying) "Pause" else "Play",
                        tint = Color.White,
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
                .height(2.5.dp),
            color = animatedBright,
            trackColor = Color(0x1EFFFFFF),
            strokeCap = StrokeCap.Round
        )
    }
}
