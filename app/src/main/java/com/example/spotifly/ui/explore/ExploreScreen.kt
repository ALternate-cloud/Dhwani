package com.example.spotifly.ui.explore

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.spotifly.data.catalog.TrackMatching
import com.example.spotifly.data.online.OnlineMusicService
import com.example.spotifly.model.PlaybackState
import com.example.spotifly.model.Song
import com.example.spotifly.theme.DeepDescentTokens
import com.example.spotifly.theme.DefaultAccentTheme
import com.example.spotifly.theme.Glassmorphism
import com.example.spotifly.theme.LocalReduceMotion
import com.example.spotifly.theme.SpaceGroteskFontFamily
import com.example.spotifly.ui.components.DeepDescentBubbles
import com.example.spotifly.ui.components.DeepDescentRays
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/**
 * Explore: Curved Disc Carousel (v2.3.0)
 * - Dark Liquid Glass theme throughout (no light theme)
 * - Vertical S-curve carousel of vinyl-style circular discs
 * - Momentum scroll + 250ms ease-out snap to centre item
 * - Centre item is full size, upright, full opacity, and expands into a wide glass pill with Play
 * - Tapping Play plays in place (carousel stays open); tapping the disc opens FullPlayerModal
 * - Content fed exclusively from existing pools: Trending Now + Made for You + Jump back in
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ExploreScreen(
    playbackState: PlaybackState,
    recentlyPlayed: List<Song>,
    trendingPool: List<Song> = OnlineMusicService.trendingHits,
    accentColor: Color = DefaultAccentTheme.primary,
    accentBright: Color = DefaultAccentTheme.bright,
    onPlayInPlace: (List<Song>, Int) -> Unit,
    onOpenPlayer: (List<Song>, Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current

    // Build de-duplicated pool from Trending Now + Made for You (artist mixes from history) + Jump back in
    val exploreSongs = remember(trendingPool, recentlyPlayed) {
        val madeForYouSongs = recentlyPlayed
            .groupBy { TrackMatching.primaryArtist(it.artist).lowercase() }
            .filter { it.value.size >= 2 }
            .values
            .flatten()
        val combined = trendingPool + madeForYouSongs + recentlyPlayed
        val seenKeys = HashSet<String>()
        combined.filter { song ->
            val key = "${TrackMatching.normalizeTitle(song.title)}|${TrackMatching.normalizeArtist(song.artist)}"
            seenKeys.add(key) && song.id.isNotBlank()
        }.shuffled()
    }

    val startIndex = remember(exploreSongs.size) {
        if (exploreSongs.isEmpty()) 0
        else {
            val mid = Int.MAX_VALUE / 2
            mid - (mid % exploreSongs.size)
        }
    }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = startIndex)
    val snapFlingBehavior = rememberSnapFlingBehavior(lazyListState = listState)

    val centerIndex by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
            layoutInfo.visibleItemsInfo.minByOrNull { item ->
                abs((item.offset + item.size / 2) - viewportCenter)
            }?.index ?: 0
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DeepDescentTokens.DepthGradientBrush)
    ) {
        DeepDescentRays(height = 420.dp, alpha = 0.08f)
        DeepDescentBubbles()
        // Subtle dark aurora glow behind the S-curve centre
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.18f),
                            Color(0xFF0A0A0E)
                        ),
                        radius = 900f
                    )
                )
        )

        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .align(Alignment.TopCenter),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color(0x28FFFFFF))
                    .border(1.dp, Glassmorphism.specularBorderBrush, CircleShape)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Explore",
                    fontFamily = SpaceGroteskFontFamily,
                    color = DeepDescentTokens.TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Unlimited · ${exploreSongs.size} tracks in rotation",
                    color = DeepDescentTokens.TextSubtext,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.size(42.dp))
        }

        if (exploreSongs.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No tracks available to explore yet",
                    color = Color(0xB3FFFFFF),
                    fontSize = 14.sp
                )
            }
        } else {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 74.dp, bottom = 84.dp)
            ) {
                val itemHeightDp = 152.dp
                val verticalPad = ((maxHeight - itemHeightDp) / 2f).coerceAtLeast(24.dp)
                val curveAmplitudePx = with(LocalDensity.current) { 46.dp.toPx() }

                LazyColumn(
                    state = listState,
                    flingBehavior = snapFlingBehavior,
                    contentPadding = PaddingValues(vertical = verticalPad),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        count = Int.MAX_VALUE,
                        key = { idx -> "explore_${idx}" }
                    ) { index ->
                        val songIndex = index % exploreSongs.size
                        val song = exploreSongs[songIndex]
                        val isCentered = index == centerIndex
                        val isPlayingThis = playbackState.currentSong?.id == song.id && playbackState.isPlaying

                        // Compute normalized distance from viewport centre using transform/opacity only
                        val itemNormOffset by remember(index) {
                            derivedStateOf {
                                val layoutInfo = listState.layoutInfo
                                val info = layoutInfo.visibleItemsInfo.firstOrNull { it.index == index }
                                if (info == null || layoutInfo.viewportSize.height == 0) {
                                    1.2f
                                } else {
                                    val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2f
                                    val itemCenter = info.offset + info.size / 2f
                                    val halfHeight = (layoutInfo.viewportSize.height / 2f).coerceAtLeast(1f)
                                    ((itemCenter - viewportCenter) / halfHeight).coerceIn(-1.5f, 1.5f)
                                }
                            }
                        }

                        val absOffset = abs(itemNormOffset).coerceIn(0f, 1.3f)
                        val discScale = (1.0f - absOffset * 0.34f).coerceIn(0.62f, 1.0f)
                        val discAlpha = (1.0f - absOffset * 0.50f).coerceIn(0.42f, 1.0f)
                        val tiltX = (-itemNormOffset * 22f).coerceIn(-26f, 26f)
                        val tiltY = (sin(itemNormOffset * PI.toFloat() * 0.65f) * 14f)
                        val sCurveShiftX = if (isCentered) 0f else sin(itemNormOffset * PI.toFloat() * 0.75f) * curveAmplitudePx

                        val pillAnimMs = if (reduceMotion) 120 else 250
                        val targetScale by animateFloatAsState(
                            targetValue = if (isCentered) 1.0f else discScale,
                            animationSpec = tween(durationMillis = pillAnimMs, easing = FastOutSlowInEasing),
                            label = "discScale"
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(itemHeightDp)
                                .padding(horizontal = 18.dp)
                                .graphicsLayer {
                                    translationX = sCurveShiftX
                                    scaleX = targetScale
                                    scaleY = targetScale
                                    alpha = discAlpha
                                    rotationX = if (isCentered) 0f else tiltX
                                    rotationY = if (isCentered) 0f else tiltY
                                    cameraDistance = 14f * density
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                modifier = Modifier
                                    .then(
                                        if (isCentered) {
                                            Modifier
                                                .fillMaxWidth()
                                                .shadow(20.dp, RoundedCornerShape(40.dp), ambientColor = accentColor)
                                                .clip(RoundedCornerShape(40.dp))
                                                .background(
                                                    Brush.horizontalGradient(
                                                        colors = listOf(
                                                            Color(0x30FFFFFF),
                                                            Color(0x1EFFFFFF),
                                                            accentColor.copy(alpha = 0.22f)
                                                        )
                                                    )
                                                )
                                                .border(
                                                    1.dp,
                                                    Glassmorphism.accentGlassBorderBrush(accentColor),
                                                    RoundedCornerShape(40.dp)
                                                )
                                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                        } else {
                                            Modifier.padding(vertical = 6.dp)
                                        }
                                    ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                // Vinyl Circular Disc — tapping disc opens full player
                                Box(
                                    modifier = Modifier
                                        .size(if (isCentered) 104.dp else 94.dp)
                                        .shadow(
                                            elevation = if (isCentered) 18.dp else 8.dp,
                                            shape = CircleShape,
                                            ambientColor = if (isCentered) accentColor else Color.Black
                                        )
                                        .clip(CircleShape)
                                        .background(Color(0xFF14141C))
                                        .border(
                                            width = if (isCentered) 2.dp else 1.dp,
                                            color = if (isCentered) accentBright else Color(0x40FFFFFF),
                                            shape = CircleShape
                                        )
                                        .clickable { onOpenPlayer(exploreSongs, songIndex) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (!song.artworkUrl.isNullOrEmpty()) {
                                        AsyncImage(
                                            model = song.artworkUrl,
                                            contentDescription = song.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.MusicNote,
                                            contentDescription = null,
                                            tint = Color(0xB3FFFFFF),
                                            modifier = Modifier.size(34.dp)
                                        )
                                    }

                                    // Vinyl spindle center hole
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xEE0A0A0E))
                                            .border(1.5.dp, Color(0x66FFFFFF), CircleShape)
                                    )
                                }

                                // Expanded wide glass pill info + Play button when centred
                                AnimatedVisibility(
                                    visible = isCentered,
                                    enter = fadeIn(tween(pillAnimMs)) + expandHorizontally(tween(pillAnimMs)),
                                    exit = fadeOut(tween(120)) + shrinkHorizontally(tween(120))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(start = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = song.title,
                                                color = Color.White,
                                                fontSize = 15.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(3.dp))
                                            Text(
                                                text = song.artist,
                                                color = Color(0xB3FFFFFF),
                                                fontSize = 12.5.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(10.dp))

                                        // Play button (plays in place, carousel stays open)
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .shadow(10.dp, CircleShape, ambientColor = accentColor)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.radialGradient(
                                                        colors = listOf(accentBright, accentColor)
                                                    )
                                                )
                                                .clickable { onPlayInPlace(exploreSongs, songIndex) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (isPlayingThis) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                contentDescription = if (isPlayingThis) "Pause" else "Play",
                                                tint = Color(0xFF0A0A0E),
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
