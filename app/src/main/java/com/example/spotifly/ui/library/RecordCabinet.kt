package com.example.spotifly.ui.library

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.spotifly.model.Song
import kotlinx.coroutines.launch
import kotlin.math.abs

private val frameShape = RoundedCornerShape(12.dp)
private val sleeveShape = RoundedCornerShape(4.dp)
private val leatherShape = RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp, bottomStart = 1.dp, bottomEnd = 1.dp)
private val cabinetInk = Color(0xFFF1E5D3)
private val cabinetMuted = Color(0xFFBEA995)
private val brass = Color(0xFFC8A17D)
private val cabinetCase = Color(0xFF160F0C)
private val cabinetLine = cabinetInk.copy(alpha = 0.16f)
private val easeOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private val wood = Brush.horizontalGradient(listOf(Color(0xFF38271F), Color(0xFF51392C), Color(0xFF38271F)))
private val ledge = Brush.verticalGradient(listOf(brass, Color(0xFF604332), Color(0xFF38271F)))
private val chamber = Brush.verticalGradient(listOf(Color(0xFF35291E), Color(0xFF1D1916), Color(0xFF1B1713)))
private val spineColors = listOf(
    Color(0xFF685A3C), Color(0xFF4C526D), Color(0xFF744437), Color(0xFF754B56),
    Color(0xFF575139), Color(0xFF78543E), Color(0xFF614537), Color(0xFF3A5A51)
)
private val spineShading = Brush.horizontalGradient(
    0f to Color.Black.copy(alpha = 0.38f),
    0.34f to Color(0x22FFE3CB),
    0.67f to Color.Transparent,
    1f to Color.Black.copy(alpha = 0.42f)
)

@Composable
internal fun RecordCabinet(
    songs: List<Song>,
    currentSongId: String?,
    favorites: Set<String>,
    onPlay: (Int) -> Unit,
    onFavorite: (Song) -> Unit,
    onMore: ((Int) -> Unit)?,
    isPlaying: Boolean = false,
    onTogglePlayback: (() -> Unit)? = null
) {
    if (songs.isEmpty()) return

    var pulledId by rememberSaveable { mutableStateOf<String?>(null) }
    val pulledIndex = songs.indexOfFirst { it.id == pulledId }
    val pulledSong = songs.getOrNull(pulledIndex)
    val pager = rememberPagerState { songs.size }
    val transition = updateTransition(pulledSong, label = "Record cabinet")
    val pullRecord: (Int) -> Unit = { index ->
        pager.requestScrollToPage(index)
        pulledId = songs[index].id
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, frameShape)
            .clip(frameShape)
            .background(wood)
            .drawBehind {
                val spacing = 11.dp.toPx()
                repeat((size.height / spacing).toInt()) { row ->
                    val y = (row + 1) * spacing
                    drawLine(Color(0x33160E09), Offset(0f, y), Offset(size.width, y + 4.dp.toPx()), 1.5.dp.toPx())
                    drawLine(Color(0x15FFE7CC), Offset(0f, y + 2.dp.toPx()), Offset(size.width, y + 6.dp.toPx()))
                }
            }
            .border(1.dp, Color(0xFF896449), frameShape)
            .padding(8.dp)
    ) {
        transition.AnimatedContent(
            modifier = Modifier.fillMaxWidth().background(chamber).border(1.dp, cabinetLine),
            contentKey = { it?.id },
            transitionSpec = {
                val returning = targetState == null
                val enter = fadeIn(tween(230, delayMillis = if (returning) 160 else 65)) +
                    slideInVertically(tween(440, easing = easeOut)) { if (returning) -it / 12 else it / 5 }
                val exit = fadeOut(tween(165, delayMillis = if (returning) 125 else 0)) +
                    slideOutVertically(tween(320, easing = easeOut)) { if (returning) it / 6 else -it / 12 }
                (enter togetherWith exit).using(SizeTransform(clip = true))
            }
        ) { song ->
            if (song == null) {
                CoverCarousel(songs, pager, pullRecord)
            } else {
                val index = songs.indexOfFirst { it.id == song.id }
                val active = song.id == currentSongId
                ExtractedRecord(
                    song = song,
                    color = spineColors[index.coerceAtLeast(0) % spineColors.size],
                    showing = transition.targetState?.id == song.id,
                    playing = active && isPlaying,
                    canPause = onTogglePlayback != null,
                    current = active,
                    liked = song.id in favorites,
                    onReturn = { pulledId = null },
                    onPlay = {
                        if (active && onTogglePlayback != null) onTogglePlayback()
                        else if (index >= 0) onPlay(index)
                    },
                    onFavorite = { onFavorite(song) },
                    onMore = onMore?.takeIf { index >= 0 }?.let { { it(index) } }
                )
            }
        }
        RecordSpines(
            songs = songs,
            pulledIndex = pulledIndex,
            focusedIndex = if (pulledIndex >= 0) pulledIndex else pager.settledPage,
            onPull = pullRecord
        )
    }
}

@Composable
private fun CoverCarousel(songs: List<Song>, pager: PagerState, onPull: (Int) -> Unit) {
    val scope = rememberCoroutineScope()
    val focused = pager.currentPage.coerceIn(songs.indices)
    val song = songs[focused]
    fun center(index: Int) {
        if (index in songs.indices) scope.launch { pager.animateScrollToPage(index) }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val coverSize = (maxWidth * 0.40f).coerceIn(90.dp, 180.dp)
            val gutter = ((maxWidth - coverSize) / 2).coerceAtLeast(0.dp)
            HorizontalPager(
                state = pager,
                key = { songs[it].id },
                pageSize = PageSize.Fixed(coverSize),
                contentPadding = PaddingValues(horizontal = gutter),
                pageSpacing = 8.dp,
                modifier = Modifier.fillMaxWidth().height(coverSize + 40.dp)
            ) { index ->
                val centered = index == focused
                val title = songs[index].title
                CabinetCover(
                    songs[index],
                    spineColors[index % spineColors.size],
                    Modifier
                        .size(coverSize)
                        .graphicsLayer {
                            val offset = (pager.currentPage - index) + pager.currentPageOffsetFraction
                            val distance = abs(offset).coerceIn(0f, 1f)
                            val scale = 1f - distance * 0.16f
                            scaleX = scale
                            scaleY = scale
                            rotationY = offset.coerceIn(-1f, 1f) * 12f
                            alpha = 1f - distance * 0.28f
                            cameraDistance = 12f * density
                        }
                        .clickable(role = Role.Button) { if (centered) onPull(index) else center(index) }
                        .semantics {
                            contentDescription = if (centered) "Pull out $title" else "Center $title"
                        }
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 6.dp, end = 6.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CoverArrow(previous = true, enabled = focused > 0) { center(focused - 1) }
            Column(Modifier.weight(1f).padding(horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    song.title, color = cabinetInk, fontFamily = FontFamily.Serif, fontSize = 24.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(
                    song.artist.ifBlank { "Unknown artist" }, color = cabinetMuted, fontSize = 13.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            CoverArrow(previous = false, enabled = focused < songs.lastIndex) { center(focused + 1) }
        }
    }
}

@Composable
private fun CoverArrow(previous: Boolean, enabled: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(48.dp)) {
        Box(
            modifier = Modifier.size(43.dp).border(1.dp, cabinetLine, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (previous) Icons.AutoMirrored.Filled.KeyboardArrowLeft else Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = if (previous) "Previous cover" else "Next cover",
                tint = if (enabled) brass else brass.copy(alpha = 0.38f)
            )
        }
    }
}

@Composable
private fun RecordSpines(songs: List<Song>, pulledIndex: Int, focusedIndex: Int, onPull: (Int) -> Unit) {
    val state = rememberLazyListState()
    LaunchedEffect(focusedIndex) {
        if (focusedIndex in songs.indices && state.layoutInfo.visibleItemsInfo.none { it.index == focusedIndex }) {
            state.animateScrollToItem(focusedIndex)
        }
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(cabinetCase, Color(0xFF261A14))))
            .border(1.dp, cabinetLine)
    ) {
        Text(
            "RECORD SHELF",
            modifier = Modifier.padding(start = 12.dp, top = 12.dp).semantics { heading() },
            color = cabinetMuted, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold,
            fontSize = 11.sp, letterSpacing = 1.sp
        )
        LazyRow(
            state = state,
            contentPadding = PaddingValues(horizontal = 6.dp),
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier.fillMaxWidth().height(142.dp)
        ) {
            itemsIndexed(songs, key = { _, song -> song.id }) { index, song ->
                RecordSpine(song, index, selected = index == pulledIndex) { onPull(index) }
            }
        }
        Box(Modifier.fillMaxWidth().height(8.dp).background(ledge))
    }
}

@Composable
private fun RecordSpine(song: Song, index: Int, selected: Boolean, onPull: () -> Unit) {
    val measure = rememberTextMeasurer()
    val lift by animateFloatAsState(if (selected) 10f else 0f, tween(220, easing = easeOut), label = "Record spine lift")
    Box(
        modifier = Modifier
            .width(48.dp)
            .height((104 + index % 7 * 3).dp)
            .offset { IntOffset(0, (-lift).dp.roundToPx()) }
            .padding(horizontal = 2.dp)
            .clip(leatherShape)
            .background(spineColors[index % spineColors.size])
            .background(spineShading)
            .border(1.dp, if (selected) brass else cabinetLine, leatherShape)
            .selectable(selected = selected, role = Role.Button, onClick = onPull)
            .semantics { contentDescription = "Pull out ${song.title} from shelf" },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val text = measure.measure(
                song.title,
                style = TextStyle(color = cabinetInk, fontFamily = FontFamily.Monospace, fontSize = 12.sp),
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                constraints = Constraints(maxWidth = (size.height - 16.dp.toPx()).toInt().coerceAtLeast(0))
            )
            rotate(degrees = 90f) {
                drawText(text, topLeft = center - Offset(text.size.width / 2f, text.size.height / 2f))
            }
        }
    }
}

@Composable
private fun CabinetCover(song: Song, color: Color, modifier: Modifier) {
    Box(
        modifier = modifier
            .shadow(5.dp, sleeveShape)
            .clip(sleeveShape)
            .background(Brush.linearGradient(listOf(color, cabinetCase)))
            .border(1.dp, brass.copy(alpha = 0.65f), sleeveShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            song.title,
            color = cabinetInk,
            fontFamily = FontFamily.Serif,
            textAlign = TextAlign.Center,
            fontSize = 19.sp,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(8.dp).clearAndSetSemantics {}
        )
        song.artworkUrl?.takeIf(String::isNotBlank)?.let { artwork ->
            AsyncImage(
                model = artwork,
                contentDescription = null,
                modifier = Modifier.fillMaxSize().padding(1.dp),
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
private fun ExtractedRecord(
    song: Song,
    color: Color,
    showing: Boolean,
    playing: Boolean,
    canPause: Boolean,
    current: Boolean,
    liked: Boolean,
    onReturn: () -> Unit,
    onPlay: () -> Unit,
    onFavorite: () -> Unit,
    onMore: (() -> Unit)?
) {
    val extension = remember { Animatable(0f) }
    LaunchedEffect(showing) {
        extension.animateTo(
            targetValue = if (showing) 1f else 0f,
            animationSpec = tween(
                durationMillis = if (showing) 470 else 210,
                delayMillis = if (showing && extension.value == 0f) 150 else 0,
                easing = easeOut
            )
        )
    }
    Column(
        Modifier.fillMaxWidth().padding(start = 12.dp, top = 16.dp, end = 12.dp, bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BoxWithConstraints(
            Modifier.fillMaxWidth(0.87f),
            contentAlignment = Alignment.Center
        ) {
            val jacket = (maxWidth / 1.68f).coerceAtMost(190.dp)
            Box(Modifier.width(jacket * 1.68f).height(jacket)) {
                VinylDisc(
                    color = color,
                    spinning = playing,
                    modifier = Modifier.size(jacket * 0.96f).align(Alignment.CenterStart).graphicsLayer {
                        translationX = (jacket * 0.62f).toPx() * extension.value
                        alpha = extension.value
                    }
                )
                Tonearm(playing = playing, modifier = Modifier.align(Alignment.TopEnd).graphicsLayer {
                    alpha = extension.value
                })
                CabinetCover(song, color, Modifier.size(jacket))
            }
        }
        Text(
            song.title, color = cabinetInk, fontFamily = FontFamily.Serif, fontSize = 26.sp,
            textAlign = TextAlign.Center, modifier = Modifier.padding(top = 12.dp)
        )
        Text(song.artist.ifBlank { "Unknown artist" }, color = cabinetMuted, fontSize = 13.sp, textAlign = TextAlign.Center)
        if (current) Text(if (playing) "Playing" else "Current track", color = brass, fontSize = 12.sp)
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            val pause = playing && canPause
            Button(
                onClick = onPlay,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = brass, contentColor = cabinetCase)
            ) {
                Icon(if (pause) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null)
                Text(if (pause) "Pause record" else "Play record", Modifier.padding(start = 4.dp))
            }
            IconButton(onClick = onFavorite) {
                Icon(
                    if (liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = if (liked) "Unlike track" else "Like track",
                    tint = if (liked) brass else cabinetInk
                )
            }
            if (onMore != null) {
                IconButton(onClick = onMore) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Track options", tint = cabinetInk)
                }
            }
        }
        TextButton(onClick = onReturn) { Text("Return to shelf", color = brass) }
    }
}

@Composable
private fun VinylDisc(color: Color, spinning: Boolean, modifier: Modifier) {
    val rotation = if (spinning) {
        val motor = rememberInfiniteTransition(label = "Turntable")
        motor.animateFloat(0f, 360f, infiniteRepeatable(tween(1800, easing = LinearEasing)), label = "Vinyl rotation")
    } else {
        null
    }
    Canvas(modifier.graphicsLayer { rotationZ = rotation?.value ?: 0f }) {
        val radius = size.minDimension / 2f
        drawCircle(
            Brush.sweepGradient(
                listOf(Color(0xFF11100F), Color(0xFF49423B), Color(0xFF181716), Color(0xFF35312D), Color(0xFF11100F))
            )
        )
        repeat(18) { groove ->
            drawCircle(
                Color(0x2DDCCCBA), radius * (0.35f + groove * 0.035f),
                style = Stroke(width = 0.65.dp.toPx())
            )
        }
        drawCircle(color, radius * 0.34f)
        drawCircle(cabinetInk.copy(alpha = 0.35f), radius * 0.27f, style = Stroke(width = 1.dp.toPx()))
        drawCircle(cabinetCase, radius * 0.047f)
        drawCircle(Color(0xFF827467), radius - 0.5.dp.toPx(), style = Stroke(width = 1.dp.toPx()))
    }
}

@Composable
private fun Tonearm(playing: Boolean, modifier: Modifier) {
    val angle by animateFloatAsState(if (playing) 26f else -8f, tween(550, easing = easeOut), label = "Tonearm")
    Box(modifier.padding(top = 8.dp, end = 3.dp).size(width = 14.dp, height = 70.dp)) {
        Canvas(
            Modifier.fillMaxSize().graphicsLayer {
                rotationZ = angle
                transformOrigin = TransformOrigin(0.5f, 0.10f)
            }
        ) {
            val top = Offset(center.x, 7.dp.toPx())
            val end = Offset(center.x, size.height * 0.79f)
            drawLine(Color(0xFFB8B0A5), top, end, strokeWidth = 3.dp.toPx())
            drawLine(Color(0xFFB8B0A5), end, end + Offset(-4.dp.toPx(), 10.dp.toPx()), strokeWidth = 5.dp.toPx())
            drawCircle(Color(0xFF5D534A), 6.dp.toPx(), top)
            drawCircle(Color(0xFFD7CBBC), 3.dp.toPx(), top)
        }
    }
}
