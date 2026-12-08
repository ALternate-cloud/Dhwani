package com.example.spotifly.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.math.abs
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.spotifly.data.online.StreamQualityResolver
import com.example.spotifly.model.PlaybackState
import com.example.spotifly.model.RepeatMode
import com.example.spotifly.model.StreamQuality
import com.example.spotifly.theme.DarkPalette
import com.example.spotifly.theme.DefaultAccentTheme
import com.example.spotifly.theme.Glassmorphism
import com.example.spotifly.theme.LocalReduceMotion
import com.example.spotifly.theme.LocalSpotiflyPalette
import com.example.spotifly.theme.SpotifyCard
import com.example.spotifly.theme.SpotifyDarkGray
import com.example.spotifly.theme.SpotifyGreen
import com.example.spotifly.theme.SpotifyGreenBright
import com.example.spotifly.theme.SpotifyBlack
import com.example.spotifly.theme.SpotifyTextSecondary
import com.example.spotifly.theme.SpotifyWhite

enum class NowPlayingMode {
    CURVED,
    IMMERSIVE
}

private val sleepTimerOptions = listOf(5, 10, 15, 30, 45, 60)

/**
 * Priority 1: Curved Music Player from Reference Screenshot
 *
 * Distinctive Now Playing interface:
 * - Large curved progress arc above playback controls
 * - Heart / favourite indicator integrated into the arc
 * - Glowing neon circular Play/Pause button in the centre with white center and dark pause bars
 * - Previous and Next buttons on either side
 * - Shuffle and Repeat controls
 * - Dark black/burgundy background with red/pink neon lighting
 * - Track title and artist above the curved progress section
 * - Interactive and smooth progress synchronized with playback
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullPlayerModal(
    playbackState: PlaybackState,
    isFavorite: Boolean,
    isDownloaded: Boolean = false,
    isDownloading: Boolean = false,
    downloadProgressPercent: Int? = null,
    sleepTimerEndMs: Long? = null,
    sleepAtEndOfTrack: Boolean = false,
    streamQuality: StreamQuality = StreamQuality.AUTO,
    dataSaver: Boolean = false,
    onDismiss: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleRepeat: () -> Unit,
    onFavoriteClick: () -> Unit,
    onDownloadClick: () -> Unit = {},
    onCancelDownloadClick: () -> Unit = {},
    onAddToPlaylistClick: () -> Unit = {},
    onToggleAutoplay: () -> Unit = {},
    onSetPlaybackSpeed: (Float) -> Unit = {},
    onStartSleepTimer: (Int) -> Unit = {},
    onStartSleepTimerAtEndOfTrack: () -> Unit = {},
    onCancelSleepTimer: () -> Unit = {},
    onSelectQueueIndex: (Int) -> Unit = {},
    onOpenQueue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val song = playbackState.currentSong ?: return
    val context = LocalContext.current
    val reduceMotion = LocalReduceMotion.current

    var showLyrics by remember { mutableStateOf(false) }
    var showMoreSheet by remember { mutableStateOf(false) }
    var showSpeedDialog by remember { mutableStateOf(false) }
    var showSleepTimerDialog by remember { mutableStateOf(false) }
    var showShareModal by remember { mutableStateOf(false) }
    var playerMode by remember { mutableStateOf(NowPlayingMode.CURVED) }

    // Live palette extraction from album art (600ms crossfade, Electric Blue fallback)
    var livePalette by remember { mutableStateOf<LiveArtPalette?>(null) }
    LaunchedEffect(song.artworkUrl, song.id) {
        livePalette = extractLiveArtPalette(
            context = context,
            model = song.artworkUrl,
            fallbackAccent = DefaultAccentTheme.primary,
            fallbackBright = DefaultAccentTheme.bright
        )
    }
    val paletteAnimMs = if (reduceMotion) 120 else 500
    val animatedDominant by animateColorAsState(
        targetValue = livePalette?.dominant ?: Color(0xFF101828),
        animationSpec = tween(durationMillis = paletteAnimMs),
        label = "liveDominant"
    )
    val animatedDeckColor by animateColorAsState(
        targetValue = livePalette?.deckSurface ?: Color(0xFF131D30),
        animationSpec = tween(durationMillis = paletteAnimMs),
        label = "liveDeck"
    )
    val animatedAccent by animateColorAsState(
        targetValue = livePalette?.accent ?: DefaultAccentTheme.primary,
        animationSpec = tween(durationMillis = paletteAnimMs),
        label = "liveAccent"
    )
    val animatedBright by animateColorAsState(
        targetValue = livePalette?.accentBright ?: DefaultAccentTheme.bright,
        animationSpec = tween(durationMillis = paletteAnimMs),
        label = "liveBright"
    )

    val accent = if (playerMode == NowPlayingMode.CURVED) animatedAccent else SpotifyGreen
    val accentBright = if (playerMode == NowPlayingMode.CURVED) animatedBright else SpotifyGreenBright

    // Deck rise entrance animation (400ms ease-out)
    var deckEntered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { deckEntered = true }
    val deckRiseFraction by animateFloatAsState(
        targetValue = if (deckEntered) 0f else 1f,
        animationSpec = tween(
            durationMillis = if (reduceMotion) 120 else 400,
            easing = LinearOutSlowInEasing
        ),
        label = "deckRise"
    )

    val prevSong = remember(playbackState.queue, playbackState.currentIndex) {
        playbackState.queue.getOrNull(playbackState.currentIndex - 1)
    }
    val nextSong = remember(playbackState.queue, playbackState.currentIndex) {
        playbackState.queue.getOrNull(playbackState.currentIndex + 1)
    }

    // 100% Opaque Root Container tinted with animatedDeckColor in Curved mode so no black ever shows at edges
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (playerMode == NowPlayingMode.CURVED) animatedDeckColor else Color(0xFF0A0A0E))
    ) {
        if (playerMode == NowPlayingMode.IMMERSIVE) {
            // Atmospheric blurred album backdrop (Immersive mode untouched)
            if (!song.artworkUrl.isNullOrEmpty()) {
                AsyncImage(
                    model = song.artworkUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .blur(55.dp)
                        .alpha(0.26f)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                accent.copy(alpha = 0.40f),
                                Color(0x181014),
                                Color.Transparent
                            ),
                            center = Offset(220f, 320f),
                            radius = 850f
                        )
                    )
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xD908080B),
                                Color(0x7008080B),
                                Color(0xFA08080B)
                            )
                        )
                    )
            )
        }

        CompositionLocalProvider(LocalSpotiflyPalette provides DarkPalette) {
            if (playerMode == NowPlayingMode.IMMERSIVE) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp)
                ) {
                    Spacer(modifier = Modifier.height(28.dp))

                    // Top Header Bar: [ ✕ ] -------- [ Curved | Immersive ] -------- [ ⋮ ]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .shadow(8.dp, CircleShape, ambientColor = Color.Black)
                                .clip(CircleShape)
                                .background(Glassmorphism.darkGlassBrush)
                                .border(1.dp, Glassmorphism.specularBorderBrush, CircleShape)
                                .clickable(onClick = onDismiss),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Collapse",
                                tint = SpotifyWhite,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .shadow(12.dp, RoundedCornerShape(20.dp), ambientColor = Color.Black)
                                .clip(RoundedCornerShape(20.dp))
                                .background(Glassmorphism.darkGlassBrush)
                                .border(1.dp, Glassmorphism.specularBorderBrush, RoundedCornerShape(20.dp))
                                .padding(3.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Glassmorphism.transparentBrush)
                                        .clickable { playerMode = NowPlayingMode.CURVED }
                                        .padding(horizontal = 12.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = "Curved",
                                        color = Color(0xBBFFFFFF),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Glassmorphism.accentGlassBrush(accent))
                                        .border(1.dp, Glassmorphism.accentGlassBorderBrush(accent), RoundedCornerShape(16.dp))
                                        .clickable { playerMode = NowPlayingMode.IMMERSIVE }
                                        .padding(horizontal = 12.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = "Immersive",
                                        color = SpotifyGreenBright,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .shadow(8.dp, CircleShape, ambientColor = Color.Black)
                                .clip(CircleShape)
                                .background(Glassmorphism.darkGlassBrush)
                                .border(1.dp, Glassmorphism.specularBorderBrush, CircleShape)
                                .clickable { showMoreSheet = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "More options",
                                tint = SpotifyWhite,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    ImmersiveNowPlayingView(
                        song = song,
                        progress = playbackState.progress,
                        durationMs = playbackState.durationMs,
                        currentPositionMs = playbackState.currentPositionMs,
                        isPlaying = playbackState.isPlaying,
                        isBuffering = playbackState.isBuffering,
                        isFavorite = isFavorite,
                        isShuffle = playbackState.isShuffle,
                        repeatMode = playbackState.repeatMode,
                        lyrics = playbackState.lyrics,
                        isLyricsLoading = playbackState.isLyricsLoading,
                        showLyrics = showLyrics,
                        onToggleLyrics = { showLyrics = !showLyrics },
                        onSeekTo = onSeekTo,
                        onPlayPauseClick = onPlayPauseClick,
                        onSkipNext = onSkipNext,
                        onSkipPrevious = onSkipPrevious,
                        onToggleShuffle = onToggleShuffle,
                        onToggleRepeat = onToggleRepeat,
                        onFavoriteClick = onFavoriteClick,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                }
            } else {
                // CURVED MODE: Full-bleed top art melting into filled circular deck
                // NOTE: no screen-wide swipe-to-skip here anymore (removed on request).
                // It covered the whole Curved screen, changed songs when sliding on the
                // cover, and raced the deck's curved queue dial for horizontal drags.
                BoxWithConstraints(
                    modifier = Modifier.fillMaxSize()
                ) {
                    val totalHeight = maxHeight
                    val artHeight = totalHeight * 0.64f
                    val deckHeight = totalHeight * 0.50f

                    // 1. Full-bleed edge-to-edge album art / Lyrics + Dedicated Title/Artist Band (top ~64% overlapping deck edges)
                    val bandBottomClearance = (totalHeight * 0.14f) + 8.dp
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(artHeight)
                            .align(Alignment.TopCenter)
                            .background(animatedDominant)
                    ) {
                        if (showLyrics) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(animatedDominant, animatedDeckColor)
                                        )
                                    )
                                    .statusBarsPadding()
                                    .padding(top = 60.dp, bottom = bandBottomClearance),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                ArtworkLyricsSlideStage(
                                    showLyrics = true,
                                    lyrics = playbackState.lyrics,
                                    isLyricsLoading = playbackState.isLyricsLoading,
                                    currentPositionMs = playbackState.currentPositionMs,
                                    onSeekTo = onSeekTo,
                                    onCloseLyrics = { showLyrics = false },
                                    accentColor = animatedAccent,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp)
                                ) {}

                                Spacer(modifier = Modifier.height(10.dp))

                                // Dedicated Title + Artist band between lyrics area and deck curve
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = song.title,
                                        color = Color.White,
                                        fontSize = 21.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = song.artist,
                                        color = Color(0xB3FFFFFF),
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        } else {
                            Crossfade(
                                targetState = song.artworkUrl,
                                animationSpec = tween(durationMillis = paletteAnimMs),
                                label = "curvedArtCrossfade",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clickable { showLyrics = true }
                            ) { artUrl ->
                                if (!artUrl.isNullOrEmpty()) {
                                    AsyncImage(
                                        model = artUrl,
                                        contentDescription = "${song.title} album cover, tap for lyrics",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(animatedAccent.copy(alpha = 0.35f), animatedDominant)
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.MusicNote,
                                            contentDescription = null,
                                            tint = Color(0x88FFFFFF),
                                            modifier = Modifier.size(72.dp)
                                        )
                                    }
                                }
                            }

                            // Top subtle scrim for floating controls readability
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp)
                                    .align(Alignment.TopCenter)
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color(0x990A0A0E), Color.Transparent)
                                        )
                                    )
                            )

                            // Bottom melt gradient: art's dominant colour blends seamlessly into deckColour
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(artHeight * 0.56f)
                                    .align(Alignment.BottomCenter)
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                Color(0x780A0A0E),
                                                animatedDominant.copy(alpha = 0.92f),
                                                animatedDeckColor
                                            )
                                        )
                                    )
                            )

                            // Dedicated Title/Artist Band above the deck curve (clean artwork, no labels on art)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = bandBottomClearance, start = 24.dp, end = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = song.title,
                                    color = Color.White,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = song.artist,
                                    color = Color(0xB3FFFFFF),
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        // Floating Top Header: [ ‹ ] ---- [ Curved | Immersive ] ---- [ ⋮ ]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 18.dp, vertical = 12.dp)
                                .align(Alignment.TopCenter),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .shadow(8.dp, CircleShape, ambientColor = Color.Black)
                                    .clip(CircleShape)
                                    .background(Color(0x550A0A0E))
                                    .border(1.dp, Color(0x45FFFFFF), CircleShape)
                                    .clickable(onClick = onDismiss),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .shadow(12.dp, RoundedCornerShape(20.dp), ambientColor = Color.Black)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color(0x660A0A0E))
                                    .border(1.dp, Color(0x38FFFFFF), RoundedCornerShape(20.dp))
                                    .padding(3.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(Glassmorphism.accentGlassBrush(animatedAccent, 0.34f))
                                            .border(1.dp, Glassmorphism.accentGlassBorderBrush(animatedAccent), RoundedCornerShape(16.dp))
                                            .clickable { playerMode = NowPlayingMode.CURVED }
                                            .padding(horizontal = 12.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = "Curved",
                                            color = animatedBright,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(Glassmorphism.transparentBrush)
                                            .clickable { playerMode = NowPlayingMode.IMMERSIVE }
                                            .padding(horizontal = 12.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = "Immersive",
                                            color = Color(0xCCFFFFFF),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .shadow(8.dp, CircleShape, ambientColor = Color.Black)
                                    .clip(CircleShape)
                                    .background(Color(0x550A0A0E))
                                    .border(1.dp, Color(0x45FFFFFF), CircleShape)
                                    .clickable { showMoreSheet = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "More options",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // 2. Filled Circular Deck rising from the bottom edge (~48% height)
                    CurvedPlayerConsole(
                        progress = playbackState.progress,
                        durationMs = playbackState.durationMs,
                        currentPositionMs = playbackState.currentPositionMs,
                        isPlaying = playbackState.isPlaying,
                        isBuffering = playbackState.isBuffering,
                        isFavorite = isFavorite,
                        isShuffle = playbackState.isShuffle,
                        repeatMode = playbackState.repeatMode,
                        onSeekTo = onSeekTo,
                        onPlayPauseClick = onPlayPauseClick,
                        onSkipNext = onSkipNext,
                        onSkipPrevious = onSkipPrevious,
                        onToggleShuffle = onToggleShuffle,
                        onToggleRepeat = onToggleRepeat,
                        onFavoriteClick = onFavoriteClick,
                        accentColor = animatedAccent,
                        accentBright = animatedBright,
                        deckColor = animatedDeckColor,
                        prevSongLabel = prevSong?.let { "${it.title} • ${it.artist}" },
                        nextSongLabel = nextSong?.let { "${it.title} • ${it.artist}" },
                        queue = playbackState.queue,
                        currentIndex = playbackState.currentIndex,
                        onSelectQueueIndex = onSelectQueueIndex,
                        isActive = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(deckHeight)
                            .align(Alignment.BottomCenter)
                            .graphicsLayer {
                                translationY = deckRiseFraction * size.height * 0.45f
                            }
                    )
                }
            }
        }
    }

    // Overflow More Options Bottom Sheet (Preserves all Dhwani capabilities)
    if (showMoreSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showMoreSheet = false },
            sheetState = sheetState,
            containerColor = Color(0xFF14050A),
            dragHandle = { BottomSheetDefaults.DragHandle(color = Color(0x40FFFFFF)) }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp)
            ) {
                // Header track summary + audio quality badges in ⋮ sheet (moved out of hero area)
                val isUnmetered = remember(song.id, streamQuality, dataSaver) {
                    StreamQualityResolver.isUnmeteredNetwork(context)
                }
                val activeKbps = StreamQualityResolver.resolvedBitrateKbps(
                    song = song,
                    quality = streamQuality,
                    dataSaver = dataSaver,
                    isUnmeteredNetwork = isUnmetered
                )
                val tierLabel = when {
                    song.isPodcast -> "PODCAST"
                    song.isLocal -> "DEVICE AUDIO"
                    isDownloaded -> "OFFLINE AUDIO"
                    dataSaver -> "DATA SAVER"
                    (activeKbps ?: 0) >= 320 -> "HIGH QUALITY"
                    activeKbps != null -> "AAC STREAM"
                    else -> "STREAMING"
                }
                val bitrateLabel = when {
                    song.isPodcast -> "SPOKEN"
                    song.isLocal -> "LOCAL"
                    isDownloaded -> "SAVED"
                    activeKbps != null -> "$activeKbps KBPS"
                    else -> "AUDIO"
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Text(
                        text = song.title,
                        color = SpotifyWhite,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = song.artist,
                        color = SpotifyTextSecondary,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Glassmorphism.accentGlassBrush(accent, 0.22f))
                                .border(1.dp, Glassmorphism.accentGlassBorderBrush(accent), RoundedCornerShape(12.dp))
                                .padding(horizontal = 9.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = tierLabel,
                                color = accentBright,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x28FFFFFF))
                                .border(1.dp, Glassmorphism.specularBorderBrush, RoundedCornerShape(12.dp))
                                .padding(horizontal = 9.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = bitrateLabel,
                                color = Color(0xEEFFFFFF),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }

                // Action: Lyrics
                MoreOptionItem(
                    icon = Icons.Default.Lyrics,
                    title = if (showLyrics) "Hide Lyrics" else "Show Lyrics",
                    tint = if (showLyrics) accent else SpotifyWhite,
                    onClick = {
                        showLyrics = !showLyrics
                        showMoreSheet = false
                    }
                )

                // Action: Queue
                MoreOptionItem(
                    icon = Icons.AutoMirrored.Filled.QueueMusic,
                    title = "Open Queue",
                    onClick = {
                        showMoreSheet = false
                        onOpenQueue()
                    }
                )

                // Action: Playback Speed
                MoreOptionItem(
                    icon = Icons.Default.Speed,
                    title = "Playback Speed (${if (playbackState.playbackSpeed == 1.0f) "1.0x" else "${playbackState.playbackSpeed}x"})",
                    onClick = {
                        showMoreSheet = false
                        showSpeedDialog = true
                    }
                )

                // Action: Sleep Timer
                MoreOptionItem(
                    icon = Icons.Default.Bedtime,
                    title = if (sleepTimerEndMs != null || sleepAtEndOfTrack) "Sleep Timer Active" else "Sleep Timer",
                    tint = if (sleepTimerEndMs != null || sleepAtEndOfTrack) accent else SpotifyWhite,
                    onClick = {
                        showMoreSheet = false
                        showSleepTimerDialog = true
                    }
                )

                // Action: Add to Playlist
                MoreOptionItem(
                    icon = Icons.AutoMirrored.Filled.PlaylistAdd,
                    title = "Add to Playlist",
                    onClick = {
                        showMoreSheet = false
                        onAddToPlaylistClick()
                    }
                )

                // Action: Download
                if (!song.isLocal) {
                    MoreOptionItem(
                        icon = if (isDownloaded) Icons.Default.DownloadDone else Icons.Default.Download,
                        title = when {
                            isDownloading -> "Downloading… ${downloadProgressPercent ?: 0}%"
                            isDownloaded -> "Downloaded"
                            else -> "Download Track"
                        },
                        tint = if (isDownloaded) accent else SpotifyWhite,
                        onClick = {
                            if (isDownloading) onCancelDownloadClick() else onDownloadClick()
                            showMoreSheet = false
                        }
                    )
                }

                // Action: Autoplay
                MoreOptionItem(
                    icon = Icons.Default.AllInclusive,
                    title = "Autoplay Similar Songs",
                    tint = if (playbackState.isAutoplay) accent else SpotifyWhite,
                    onClick = {
                        onToggleAutoplay()
                    }
                )

                // Action: Share Story & Card
                MoreOptionItem(
                    icon = Icons.Default.Share,
                    title = "Share Music Story / Card",
                    onClick = {
                        showMoreSheet = false
                        showShareModal = true
                    }
                )

                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }

    // Shareable Story & Card Generator Modal
    if (showShareModal) {
        ShareCardModal(
            song = song,
            lyrics = playbackState.lyrics,
            onDismiss = { showShareModal = false }
        )
    }

    // Playback Speed Dialog
    if (showSpeedDialog) {
        val speeds = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f)
        AlertDialog(
            onDismissRequest = { showSpeedDialog = false },
            containerColor = Color(0xFF16060B),
            title = {
                Text(
                    text = "Playback Speed",
                    color = SpotifyWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    speeds.forEach { speed ->
                        val isSelected = playbackState.playbackSpeed == speed
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) accent.copy(alpha = 0.15f) else Color.Transparent)
                                .clickable {
                                    onSetPlaybackSpeed(speed)
                                    showSpeedDialog = false
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (speed == 1.0f) "1.0x (Normal)" else "${speed}x",
                                color = if (isSelected) accent else SpotifyWhite,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 15.sp
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = accent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSpeedDialog = false }) {
                    Text("Close", color = accent)
                }
            }
        )
    }

    // Sleep Timer Dialog
    if (showSleepTimerDialog) {
        SleepTimerDialog(
            sleepTimerEndMs = sleepTimerEndMs,
            sleepAtEndOfTrack = sleepAtEndOfTrack,
            onSelect = { minutes ->
                onStartSleepTimer(minutes)
                showSleepTimerDialog = false
            },
            onSelectEndOfTrack = {
                onStartSleepTimerAtEndOfTrack()
                showSleepTimerDialog = false
            },
            onCancel = {
                onCancelSleepTimer()
                showSleepTimerDialog = false
            },
            onDismiss = { showSleepTimerDialog = false }
        )
    }
}

@Composable
private fun MoreOptionItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    tint: Color = SpotifyWhite,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            color = tint,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun SleepTimerDialog(
    sleepTimerEndMs: Long?,
    sleepAtEndOfTrack: Boolean = false,
    onSelect: (Int) -> Unit,
    onSelectEndOfTrack: () -> Unit = {},
    onCancel: () -> Unit,
    onDismiss: () -> Unit
) {
    val accent = SpotifyGreen
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF16060B),
        icon = {
            Icon(
                imageVector = Icons.Default.Bedtime,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text(
                text = "Sleep Timer",
                color = SpotifyWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                val remainingMs = sleepTimerEndMs?.let { (it - System.currentTimeMillis()).coerceAtLeast(0L) }
                val infoText = when {
                    remainingMs != null && remainingMs <= 30_000L ->
                        "Fading volume gently… pausing in ${(remainingMs / 1000L).coerceAtLeast(1L)}s."
                    remainingMs != null ->
                        "Pausing in ${(remainingMs / 60_000L).coerceAtLeast(1L)} min with a gentle 30s fade-out."
                    else ->
                        "Music tapers volume gently over the final 30 seconds before pausing."
                }
                Text(
                    text = infoText,
                    color = if (remainingMs != null && remainingMs <= 30_000L) accent else SpotifyTextSecondary,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(14.dp))
                for (row in sleepTimerOptions.chunked(3)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        for (minutes in row) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SpotifyDarkGray,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onSelect(minutes) }
                            ) {
                                Text(
                                    text = "$minutes min",
                                    color = SpotifyWhite,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier
                                        .padding(vertical = 12.dp)
                                        .wrapContentWidth(Alignment.CenterHorizontally)
                                )
                            }
                        }
                        if (row.size < 3) {
                            repeat(3 - row.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (sleepAtEndOfTrack) accent.copy(alpha = 0.2f) else SpotifyDarkGray,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectEndOfTrack() }
                ) {
                    Text(
                        text = "End of track",
                        color = if (sleepAtEndOfTrack) accent else SpotifyWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .padding(vertical = 12.dp)
                            .wrapContentWidth(Alignment.CenterHorizontally)
                    )
                }
            }
        },
        confirmButton = {
            if (sleepTimerEndMs != null || sleepAtEndOfTrack) {
                TextButton(onClick = onCancel) {
                    Text("Cancel timer", color = accent)
                }
            } else {
                TextButton(onClick = onDismiss) {
                    Text("Close", color = accent)
                }
            }
        }
    )
}