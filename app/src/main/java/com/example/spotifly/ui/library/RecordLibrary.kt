package com.example.spotifly.ui.library

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.spotifly.model.Playlist
import com.example.spotifly.theme.SpotifyGreen
import com.example.spotifly.theme.SpotifyTextSecondary
import com.example.spotifly.theme.SpotifyWhite
import java.io.File

private val jacketShape = RoundedCornerShape(5.dp)
private val jacketInk = Color(0xFFF6DDD1)
private val jacketPaper = Brush.linearGradient(listOf(Color(0xFF6B3B49), Color(0xFF251822)))
private val shelfWood = Brush.verticalGradient(listOf(Color(0xFFA87550), Color(0xFF493127)))

@Composable
internal fun PlaylistRecordTile(
    playlist: Playlist,
    modifier: Modifier = Modifier,
    isLikedSongs: Boolean = false,
    onClick: () -> Unit
) {
    val artwork = remember(playlist.coverPath, playlist.songs) {
        playlist.coverPath?.let { listOf(File(it)) }
            ?: playlist.songs.asSequence().mapNotNull { it.artworkUrl?.takeIf(String::isNotBlank) }
                .distinct().take(4).toList()
    }
    RecordTile(
        title = playlist.name,
        subtitle = if (playlist.songs.size == 1) "1 track" else "${playlist.songs.size} tracks",
        artwork = artwork,
        fallback = if (isLikedSongs) Icons.Default.Favorite else Icons.Default.MusicNote,
        modifier = modifier,
        onClick = onClick
    )
}

@Composable
internal fun RecordViewSwitch(showRecords: Boolean, onChange: (Boolean) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = !showRecords, onClick = { onChange(false) }, label = { Text("Tracks") })
        FilterChip(selected = showRecords, onClick = { onChange(true) }, label = { Text("Records") })
    }
}

@Composable
private fun RecordTile(
    title: String,
    subtitle: String,
    artwork: List<Any>,
    modifier: Modifier,
    fallback: ImageVector = Icons.Default.MusicNote,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box {
            RecordSleeve(
                artwork = artwork,
                fallback = fallback,
                modifier = Modifier.fillMaxWidth().padding(bottom = 5.dp)
            )
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(shelfWood)
            )
        }
        Text(
            title,
            color = SpotifyWhite,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(subtitle, color = SpotifyTextSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun RecordSleeve(
    artwork: List<Any>,
    fallback: ImageVector,
    modifier: Modifier = Modifier
) {
    val labelColor = SpotifyGreen
    BoxWithConstraints(modifier.aspectRatio(1.44f)) {
        val jacketSize = maxHeight
        Canvas(
            Modifier
                .offset(x = jacketSize * 0.23f)
                .size(jacketSize * 0.96f)
                .align(Alignment.CenterStart)
        ) {
            val radius = size.minDimension / 2f
            drawCircle(
                Brush.sweepGradient(
                    listOf(Color(0xFF27262B), Color(0xFF101014), Color(0xFF37353D), Color(0xFF101014), Color(0xFF27262B))
                )
            )
            for (groove in 1..12) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.10f),
                    radius = radius * (0.35f + groove * 0.05f),
                    style = Stroke(width = 0.65.dp.toPx())
                )
            }
            drawCircle(color = labelColor, radius = radius * 0.25f)
            drawCircle(color = Color(0xFF151418), radius = radius * 0.035f)
        }
        Box(
            modifier = Modifier
                .size(jacketSize)
                .shadow(3.dp, jacketShape)
                .clip(jacketShape)
                .background(jacketPaper)
                .border(1.dp, jacketInk.copy(alpha = 0.16f), jacketShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(fallback, contentDescription = null, tint = jacketInk, modifier = Modifier.fillMaxSize(0.38f))
            when (artwork.size) {
                1 -> RecordArt(artwork.single(), Modifier.fillMaxSize())
                2 -> Row(Modifier.fillMaxSize()) {
                    artwork.forEach { model -> RecordArt(model, Modifier.weight(1f).fillMaxHeight()) }
                }
                3 -> Row(Modifier.fillMaxSize()) {
                    RecordArt(artwork.first(), Modifier.weight(1f).fillMaxHeight())
                    Column(Modifier.weight(1f).fillMaxHeight()) {
                        artwork.drop(1).forEach { model -> RecordArt(model, Modifier.weight(1f).fillMaxWidth()) }
                    }
                }
                4 -> Column(Modifier.fillMaxSize()) {
                    artwork.chunked(2).forEach { models ->
                        Row(Modifier.weight(1f)) {
                            models.forEach { model ->
                                RecordArt(model, Modifier.weight(1f).fillMaxHeight())
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecordArt(model: Any, modifier: Modifier) {
    AsyncImage(model = model, contentDescription = null, contentScale = ContentScale.Crop, modifier = modifier)
}
