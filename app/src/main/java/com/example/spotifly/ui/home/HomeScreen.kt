package com.example.spotifly.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.spotifly.data.catalog.TrackMatching
import com.example.spotifly.data.online.ChartFeed
import com.example.spotifly.data.online.OnlineMusicService
import com.example.spotifly.data.stats.ArtistStat
import com.example.spotifly.model.Album
import com.example.spotifly.model.Artist
import com.example.spotifly.model.PlaybackState
import com.example.spotifly.model.Playlist
import com.example.spotifly.model.Song
import com.example.spotifly.theme.DeepDescentTokens
import com.example.spotifly.theme.InterFontFamily
import com.example.spotifly.theme.LocalMotion3DEnabled
import com.example.spotifly.theme.LocalReduceMotion
import com.example.spotifly.theme.SpaceGroteskFontFamily
import com.example.spotifly.ui.components.DeepDescentBubbles
import com.example.spotifly.ui.components.DeepDescentChip
import com.example.spotifly.ui.components.DeepDescentEqBars
import com.example.spotifly.ui.components.DeepDescentPlayButton
import com.example.spotifly.ui.components.DeepDescentRays
import com.example.spotifly.ui.components.DeepDescentSectionHeader
import com.example.spotifly.ui.components.DeepDescentWarpRings
import com.example.spotifly.ui.components.DefaultHomeBubbles
import com.example.spotifly.ui.components.deepDescentBob
import com.example.spotifly.ui.components.deepDescentSwim
import com.example.spotifly.ui.components.pingPongEased
import com.example.spotifly.ui.components.rememberDeepDescentClockMs
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.tan

private data class Mix(
    val title: String,
    val subtitle: String,
    val artworkUrl: String?,
    val songs: List<Song>
)

@Composable
fun HomeScreen(
    playbackState: PlaybackState,
    favorites: Set<String>,
    modifier: Modifier = Modifier,
    favoriteSongs: List<Song> = emptyList(),
    recentlyPlayed: List<Song> = emptyList(),
    topArtists: List<ArtistStat> = emptyList(),
    playlists: List<Playlist> = emptyList(),
    albums: List<Album> = emptyList(),
    chartFeeds: List<ChartFeed> = emptyList(),
    isLoadingCharts: Boolean = false,
    offlineMode: Boolean = false,
    isVisible: Boolean = true,
    onSongClick: (Song) -> Unit,
    onPlayQueue: (List<Song>, Int) -> Unit = { _, _ -> },
    onFavoriteClick: (Song) -> Unit,
    onTrackMoreClick: (Song) -> Unit = {},
    onShuffleAll: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onOpenAlbum: (Album) -> Unit = {},
    onOpenArtist: (Artist) -> Unit = {},
    onOpenChart: (ChartFeed) -> Unit = {},
    onRefreshCharts: () -> Unit = {},
    onOpenStats: () -> Unit = {},
    onOpenAudioSettings: () -> Unit = {},
    onOpenDiscover: () -> Unit = {},
    onOpenExplore: () -> Unit = {},
) {
    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when (hour) {
            in 5..11 -> "Good morning"
            in 12..17 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    val trendingHits = OnlineMusicService.trendingHits
    val categories = remember { listOf("All", "Popular", "Trending", "New Releases") }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedChartId by remember(chartFeeds) {
        mutableStateOf(chartFeeds.firstOrNull()?.id ?: "curated")
    }

    val mixes = remember(recentlyPlayed) {
        recentlyPlayed
            .groupBy { it.artist.split(",").first().trim() }
            .filter { (_, songs) -> songs.size >= 2 }
            .map { (artistName, songs) ->
                Mix(
                    title = "$artistName Mix",
                    subtitle = "${songs.size} songs you played",
                    artworkUrl = songs.firstNotNullOfOrNull { it.artworkUrl },
                    songs = songs.distinctBy { it.id }
                )
            }
            .take(6)
    }

    val activeHeroSong = chartFeeds.firstOrNull()?.songs?.firstOrNull() ?: trendingHits.firstOrNull()

    val duplicateArtistUrls = remember(topArtists) {
        topArtists.mapNotNull { it.artworkUrl?.takeIf(String::isNotBlank) }
            .groupingBy { it }
            .eachCount()
            .filterValues { it > 1 }
            .keys
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DeepDescentTokens.DepthGradientBrush)
    ) {
        // Rays at the top + rising bubbles across the depth viewport
        DeepDescentRays(
            height = 560.dp,
            alpha = 0.09f,
            isVisible = isVisible
        )
        DeepDescentBubbles(
            bubbles = DefaultHomeBubbles,
            isVisible = isVisible
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 18.dp, bottom = 148.dp)
        ) {
            // 1. Header: music-note circle (violet outline), "Welcome back," + greeting + actions
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .border(2.dp, DeepDescentTokens.AccentViolet, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.MusicNote,
                                contentDescription = "Profile",
                                tint = DeepDescentTokens.AccentViolet,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Welcome back,",
                                style = DeepDescentTokens.ItemSubtitleStyle,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = greeting,
                                style = DeepDescentTokens.HeadingStyle,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DeepHeaderActionButton(
                            onClick = onOpenDiscover,
                            icon = {
                                Icon(
                                    imageVector = Icons.Default.GraphicEq,
                                    contentDescription = "Discover",
                                    tint = DeepDescentTokens.ChipText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )
                        DeepHeaderActionButton(
                            onClick = onOpenStats,
                            icon = {
                                Icon(
                                    imageVector = Icons.Default.BarChart,
                                    contentDescription = "Your listening",
                                    tint = DeepDescentTokens.ChipText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )
                        DeepHeaderActionButton(
                            onClick = onOpenSettings,
                            icon = {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = "Settings",
                                    tint = DeepDescentTokens.ChipText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )
                    }
                }
            }

            // 2. Filter chips with Bob animation
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(categories) { idx, category ->
                        DeepDescentChip(
                            text = category,
                            selected = category == selectedCategory,
                            onClick = { selectedCategory = category },
                            modifier = Modifier.deepDescentBob(
                                index = idx,
                                isVisible = isVisible,
                                durationMs = 5000,
                                delayStepMs = 1000
                            )
                        )
                    }
                }
            }

            // 3. Hero "Top Trending": Jellyfish dome + warp rings + tentacles
            if (activeHeroSong != null && (selectedCategory == "All" || selectedCategory == "Trending")) {
                item {
                    val activeHeroQueue = chartFeeds.firstOrNull()?.songs?.takeIf { it.isNotEmpty() } ?: trendingHits
                    val isFeaturedPlaying = playbackState.currentSong?.id == activeHeroSong.id && playbackState.isPlaying
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        // 5 Warp rings behind the hero dome
                        DeepDescentWarpRings(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(290.dp),
                            isVisible = isVisible
                        )

                        JellyfishHeroDome(
                            song = activeHeroSong,
                            isPlaying = isFeaturedPlaying,
                            isVisible = isVisible,
                            onClick = { onPlayQueue(activeHeroQueue, 0) }
                        )
                    }
                }
            }

            // 4. Global & Regional Charts — 20 M · SUNLIGHT ZONE
            if (!offlineMode && (chartFeeds.isNotEmpty() || isLoadingCharts)) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Text(
                                text = "Global & Regional Charts",
                                style = DeepDescentTokens.SectionTitleStyle,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            if (isLoadingCharts) {
                                CircularProgressIndicator(
                                    color = DeepDescentTokens.AccentTeal,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(14.dp)
                                )
                            } else {
                                IconButton(
                                    onClick = onRefreshCharts,
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Refresh charts",
                                        tint = DeepDescentTokens.DepthLabelColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "20 M · SUNLIGHT ZONE",
                            style = DeepDescentTokens.DepthLabelStyle
                        )
                    }
                }

                if (chartFeeds.isNotEmpty()) {
                    item {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(26.dp)
                        ) {
                            itemsIndexed(chartFeeds, key = { _, it -> "chart_porthole_${it.id}" }) { idx, chart ->
                                PortholeChartCard(
                                    chart = chart,
                                    heroArtworkUrl = activeHeroSong?.artworkUrl,
                                    index = idx,
                                    isVisible = isVisible,
                                    onCardClick = { onOpenChart(chart) },
                                    onPlayClick = {
                                        if (chart.songs.isNotEmpty()) onPlayQueue(chart.songs, 0)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // 5. Trending Now — 60 M · TWILIGHT ZONE
            val activeChartFeed = chartFeeds.firstOrNull { it.id == selectedChartId } ?: chartFeeds.firstOrNull()
            val rankedQueue = if (!offlineMode && activeChartFeed != null && selectedChartId != "curated") {
                activeChartFeed.songs
            } else {
                trendingHits
            }
            val rankedHits = rankedQueue.take(5)

            if (selectedCategory == "All" || selectedCategory == "Trending" || selectedCategory == "New Releases") {
                item {
                    Spacer(modifier = Modifier.height(22.dp))
                    DeepDescentSectionHeader(
                        title = if (selectedCategory == "New Releases") "Rising Chart Hits" else "Trending Now",
                        depthLabel = "60 M · TWILIGHT ZONE",
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                    )

                    if (!offlineMode && chartFeeds.isNotEmpty()) {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(chartFeeds, key = { "region_${it.id}" }) { feed ->
                                DeepDescentChip(
                                    text = feed.title,
                                    selected = selectedChartId == feed.id,
                                    onClick = { selectedChartId = feed.id },
                                    horizontalPadding = 12.dp,
                                    verticalPadding = 6.dp,
                                    fontSizeSp = 12f
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(DeepDescentTokens.GlassFill)
                                    .border(1.dp, DeepDescentTokens.GlassBorder, RoundedCornerShape(14.dp))
                                    .clickable(onClick = onOpenExplore)
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Explore,
                                    contentDescription = "Explore",
                                    tint = DeepDescentTokens.AccentTeal,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Explore",
                                    color = DeepDescentTokens.AccentTeal,
                                    fontFamily = InterFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                text = "See all",
                                color = DeepDescentTokens.AccentTeal,
                                fontFamily = InterFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.clickable {
                                    if (activeChartFeed != null) {
                                        onOpenChart(activeChartFeed)
                                    } else {
                                        selectedCategory = "Trending"
                                    }
                                }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }

                itemsIndexed(rankedHits, key = { idx, s -> "ranked_${selectedChartId}_${s.id}_$idx" }) { index, song ->
                    TrendingRankedTrackRow(
                        rank = index + 1,
                        song = song,
                        index = index,
                        isPlaying = playbackState.currentSong?.id == song.id && playbackState.isPlaying,
                        isFavorite = TrackMatching.isSongFavorited(song, favorites, favoriteSongs),
                        isVisible = isVisible,
                        onClick = { onPlayQueue(rankedQueue, index) },
                        onFavoriteClick = { onFavoriteClick(song) }
                    )
                }
            }

            // 6. Top Playlists — 120 M
            if (selectedCategory == "All" || selectedCategory == "Popular") {
                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    DeepDescentSectionHeader(
                        title = "Top Playlists",
                        depthLabel = "120 M",
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    )
                }

                item {
                    val displayPlaylists = if (playlists.isNotEmpty()) {
                        playlists
                    } else {
                        listOf(
                            Playlist(id = "curated_hits", name = "Today's Top Hits", songs = trendingHits.take(8)),
                            Playlist(id = "curated_chill", name = "Chill Vibes", songs = trendingHits.reversed().take(6)),
                            Playlist(id = "curated_workout", name = "Workout Energy", songs = trendingHits.shuffled().take(6))
                        )
                    }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        itemsIndexed(displayPlaylists, key = { _, it -> "pl_${it.id}" }) { idx, playlist ->
                            DeepPlaylistCard(
                                playlist = playlist,
                                index = idx,
                                isVisible = isVisible,
                                onClick = {
                                    if (playlist.songs.isNotEmpty()) onPlayQueue(playlist.songs, 0)
                                }
                            )
                        }
                    }
                }
            }

            // 7. Your Top Artists — 300 M · MIDNIGHT ZONE
            if (topArtists.isNotEmpty() && (selectedCategory == "All" || selectedCategory == "Popular")) {
                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    DeepDescentSectionHeader(
                        title = "Your Top Artists",
                        depthLabel = "300 M · MIDNIGHT ZONE",
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    )
                }
                item {
                    val topSlice = topArtists.take(10)
                    val maxPlays = (topSlice.maxOfOrNull { it.plays } ?: 1).coerceAtLeast(1)
                    val minPlays = (topSlice.minOfOrNull { it.plays } ?: 0)
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        itemsIndexed(topSlice, key = { _, it -> "top_art_${it.name}" }) { idx, stat ->
                            val bubbleDiameter = when (idx) {
                                0 -> 130.dp
                                1 -> 112.dp
                                2 -> 96.dp
                                else -> {
                                    val ratio = if (maxPlays > minPlays) {
                                        (stat.plays - minPlays).toFloat() / (maxPlays - minPlays).toFloat()
                                    } else 0.5f
                                    (96f + ratio * 34f).dp
                                }
                            }
                            TopArtistBubbleCard(
                                stat = stat,
                                index = idx,
                                diameter = bubbleDiameter,
                                isDuplicatePoster = stat.artworkUrl != null && stat.artworkUrl in duplicateArtistUrls,
                                isVisible = isVisible,
                                onClick = {
                                    onOpenArtist(
                                        Artist(
                                            id = "artist_${stat.name.lowercase().trim()}",
                                            name = stat.name,
                                            artworkUrl = stat.artworkUrl
                                        )
                                    )
                                }
                            )
                        }
                    }
                }
            }

            // 8. Jump back in — 600 M
            if (recentlyPlayed.isNotEmpty() && (selectedCategory == "All" || selectedCategory == "Popular")) {
                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    DeepDescentSectionHeader(
                        title = "Jump back in",
                        depthLabel = "600 M",
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    )
                }
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        itemsIndexed(recentlyPlayed.take(10), key = { _, it -> "recent_${it.id}" }) { idx, song ->
                            DeepRecentTile(
                                song = song,
                                index = idx,
                                isPlaying = playbackState.currentSong?.id == song.id && playbackState.isPlaying,
                                isVisible = isVisible,
                                onClick = { onSongClick(song) }
                            )
                        }
                    }
                }
            }

            // 9. Made for you — 1,000 M · ABYSS
            if (mixes.isNotEmpty() && selectedCategory == "All") {
                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    DeepDescentSectionHeader(
                        title = "Made for you",
                        depthLabel = "1,000 M · ABYSS",
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    )
                }
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        itemsIndexed(mixes, key = { _, it -> "mix_${it.title}" }) { idx, mix ->
                            DeepWideTile(
                                title = mix.title,
                                subtitle = mix.subtitle,
                                artworkUrl = mix.artworkUrl,
                                fallbackIndex = idx,
                                index = idx,
                                isVisible = isVisible,
                                onClick = {
                                    if (mix.songs.isNotEmpty()) onPlayQueue(mix.songs, 0)
                                }
                            )
                        }
                    }
                }
            }

            // 10. Albums for you — 2,000 M
            if (albums.isNotEmpty() && (selectedCategory == "All" || selectedCategory == "New Releases")) {
                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    DeepDescentSectionHeader(
                        title = "Albums for you",
                        depthLabel = "2,000 M",
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    )
                }
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        itemsIndexed(albums.take(12), key = { _, it -> "album_${it.id}" }) { idx, album ->
                            DeepWideTile(
                                title = album.title,
                                subtitle = album.displayArtist,
                                artworkUrl = album.artworkUrl,
                                fallbackIndex = idx + 2,
                                index = idx,
                                isVisible = isVisible,
                                onClick = { onOpenAlbum(album) }
                            )
                        }
                    }
                }
            }

            // 10b. Featured for You — SEABED
            item {
                Spacer(modifier = Modifier.height(24.dp))
                DeepDescentSectionHeader(
                    title = "Featured for You",
                    depthLabel = "SEABED",
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }

            itemsIndexed(trendingHits, key = { idx, s -> "feat_${s.id}_$idx" }) { index, song ->
                SeabedTrackRow(
                    song = song,
                    isPlaying = playbackState.currentSong?.id == song.id,
                    isFavorite = TrackMatching.isSongFavorited(song, favorites, favoriteSongs),
                    fallbackIndex = index,
                    onClick = { onPlayQueue(trendingHits, index) },
                    onFavoriteClick = { onFavoriteClick(song) },
                    onMoreClick = { onTrackMoreClick(song) }
                )
            }
        }
    }
}

@Composable
private fun DeepHeaderActionButton(
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(DeepDescentTokens.GlassFill)
            .border(1.dp, Color(0x667FE7F5), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        icon()
    }
}

/**
 * Jellyfish Hero Dome (350 x 250dp, top corners 175dp) with 3D dome tilt,
 * parallax inner layers, and 7 swaying tentacles below.
 */
@Composable
private fun JellyfishHeroDome(
    song: Song,
    isPlaying: Boolean,
    isVisible: Boolean,
    onClick: () -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    val motion3d = LocalMotion3DEnabled.current
    val density = LocalDensity.current.density

    val domeClockMs = rememberDeepDescentClockMs(
        isVisible = isVisible,
        enabled = !reduceMotion && motion3d
    )
    val domeT = if (!reduceMotion && motion3d) pingPongEased(domeClockMs, 6000) else 0f
    val rotX = if (!reduceMotion && motion3d) 8f - 13f * domeT else 0f
    val rotY = if (!reduceMotion && motion3d) -12f + 24f * domeT else 0f
    val domeScale = if (!reduceMotion && motion3d) 1f + 0.03f * domeT else 1f

    val tentacleClockMs = rememberDeepDescentClockMs(
        isVisible = isVisible,
        enabled = !reduceMotion
    )
    val accentTeal = DeepDescentTokens.AccentTeal

    val domeShape = RoundedCornerShape(
        topStart = DeepDescentTokens.HeroDomeTopRadius,
        topEnd = DeepDescentTokens.HeroDomeTopRadius,
        bottomStart = DeepDescentTokens.HeroDomeBottomRadius,
        bottomEnd = DeepDescentTokens.HeroDomeBottomRadius
    )

    Column(
        modifier = Modifier.widthIn(max = 350.dp).fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .drawBehind {
                    // Pre-rendered teal outer glow
                    drawRoundRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accentTeal.copy(alpha = 0.30f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = size.maxDimension * 0.72f
                        )
                    )
                }
                .graphicsLayer {
                    rotationX = rotX
                    rotationY = rotY
                    scaleX = domeScale
                    scaleY = domeScale
                    cameraDistance = 14f * density
                }
                .clip(domeShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFFC9A27A), Color(0xFF5B3F2A))
                    )
                )
                .border(1.5.dp, DeepDescentTokens.GlassBorderStrong, domeShape)
                .clickable(onClick = onClick)
        ) {
            if (!song.artworkUrl.isNullOrEmpty()) {
                AsyncImage(
                    model = song.artworkUrl,
                    contentDescription = song.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Teal-to-dark gradient over cover art
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0x475CF2D6),
                            0.85f to Color(0xE60B1030),
                            1.0f to Color(0xE60B1030)
                        )
                    )
            )

            // Chips layer (translateZ ~ 45 -> mid-high parallax)
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 66.dp)
                    .graphicsLayer {
                        translationX = rotY * 0.65f * density
                        translationY = -rotX * 0.45f * density
                    },
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DeepDescentChip(
                    text = "TOP TRENDING",
                    selected = true,
                    onClick = onClick,
                    horizontalPadding = 10.dp,
                    verticalPadding = 4.dp,
                    fontSizeSp = 10f,
                    letterSpacingSp = 1.0f
                )
                DeepDescentChip(
                    text = "LOSSLESS",
                    selected = false,
                    onClick = onClick,
                    horizontalPadding = 10.dp,
                    verticalPadding = 4.dp,
                    fontSizeSp = 10f,
                    letterSpacingSp = 1.0f
                )
            }

            // Title / artist / listeners layer (translateZ ~ 30 -> subtle parallax)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 24.dp, end = 90.dp, bottom = 22.dp)
                    .graphicsLayer {
                        translationX = rotY * 0.35f * density
                        translationY = -rotX * 0.25f * density
                    }
            ) {
                Text(
                    text = song.title,
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = DeepDescentTokens.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = song.artist,
                    style = DeepDescentTokens.ItemTitleStyle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Over 12M+ monthly listeners",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    color = DeepDescentTokens.TextSubtext,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Play button layer (translateZ ~ 70 -> highest parallax) with Ripple
            DeepDescentPlayButton(
                onClick = onClick,
                size = 54.dp,
                iconSize = 20.dp,
                violetColor = DeepDescentTokens.HomePlayViolet,
                isPlaying = isPlaying,
                showRipple = true,
                isVisible = isVisible,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 22.dp, bottom = 28.dp)
                    .graphicsLayer {
                        translationX = rotY * 1.0f * density
                        translationY = -rotX * 0.65f * density
                    }
            )
        }

        // 7 swaying tentacles directly beneath the dome
        val tentacleHeights = remember { listOf(58.dp, 68.dp, 78.dp, 58.dp, 68.dp, 78.dp, 58.dp) }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .padding(horizontal = 30.dp)
        ) {
            val count = tentacleHeights.size
            val stepX = size.width / (count - 1).coerceAtLeast(1)
            val w = 4.dp.toPx()
            val maxSkew = tan(10.0 * PI / 180.0).toFloat()

            for (i in 0 until count) {
                val hPx = tentacleHeights[i].toPx()
                val t = if (reduceMotion) 0f else pingPongEased(tentacleClockMs, 3000, delayMs = i * 450)
                val skewFactor = if (reduceMotion) -maxSkew else (-maxSkew + 2f * maxSkew * t)
                val xTop = i * stepX
                val xBottom = xTop + hPx * skewFactor

                val path = Path().apply {
                    moveTo(xTop - w / 2f, 0f)
                    lineTo(xTop + w / 2f, 0f)
                    lineTo(xBottom + w / 2f, hPx)
                    lineTo(xBottom - w / 2f, hPx)
                    close()
                }
                drawPath(
                    path = path,
                    brush = Brush.verticalGradient(
                        0.0f to accentTeal,
                        1.0f to Color.Transparent,
                        startY = 0f,
                        endY = hPx
                    )
                )
            }
        }
    }
}

/**
 * Round porthole chart card (150dp, 7dp #4B6D86 rim, inner dark ring, teal outer glow).
 * Swings rotationY -28deg to +28deg in 6s with forward push at midpoint.
 */
@Composable
private fun PortholeChartCard(
    chart: ChartFeed,
    heroArtworkUrl: String?,
    index: Int,
    isVisible: Boolean,
    onCardClick: () -> Unit,
    onPlayClick: () -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    val motion3d = LocalMotion3DEnabled.current
    val density = LocalDensity.current.density
    val enabled = !reduceMotion && motion3d
    val clockMs = rememberDeepDescentClockMs(isVisible = isVisible, enabled = enabled)

    val t = if (enabled) pingPongEased(clockMs, periodMs = 6000, delayMs = index * 800) else 0f
    val rotY = if (enabled) -28f + 56f * t else 0f
    val pushScale = if (enabled) 1f + 0.035f * t else 1f

    val distinctChartArt = remember(chart.id, chart.artworkUrl, heroArtworkUrl) {
        val primary = chart.artworkUrl?.takeIf { it.isNotBlank() && it != heroArtworkUrl }
        primary ?: chart.songs.firstOrNull { !it.artworkUrl.isNullOrBlank() && it.artworkUrl != heroArtworkUrl }?.artworkUrl
    }
    val displayArt = distinctChartArt ?: chart.artworkUrl
    val fallbackGrad = DeepDescentTokens.CoverGradients[index % DeepDescentTokens.CoverGradients.size]
    val accentTeal = DeepDescentTokens.AccentTeal

    Column(
        modifier = Modifier
            .width(150.dp)
            .graphicsLayer {
                rotationY = rotY
                scaleX = pushScale
                scaleY = pushScale
                cameraDistance = 12f * density
            }
            .clickable(onClick = onCardClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(150.dp)
                .drawBehind {
                    // Teal outer glow
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accentTeal.copy(alpha = 0.25f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = size.minDimension * 0.65f
                        )
                    )
                }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(Brush.linearGradient(fallbackGrad))
                    .border(7.dp, DeepDescentTokens.PortholeRim, CircleShape)
                    .padding(7.dp)
                    .clip(CircleShape)
                    .border(3.dp, DeepDescentTokens.PortholeInnerRing, CircleShape)
            ) {
                if (!displayArt.isNullOrBlank()) {
                    AsyncImage(
                        model = displayArt,
                        contentDescription = chart.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Public,
                        contentDescription = null,
                        tint = DeepDescentTokens.AccentTeal,
                        modifier = Modifier
                            .size(40.dp)
                            .align(Alignment.Center)
                    )
                }
            }

            DeepDescentPlayButton(
                onClick = onPlayClick,
                size = 40.dp,
                iconSize = 18.dp,
                violetColor = DeepDescentTokens.AccentViolet,
                showRipple = false,
                isVisible = isVisible,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(2.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        DeepDescentChip(
            text = chart.regionBadge.uppercase().ifBlank { chart.title.uppercase() },
            selected = true,
            onClick = onCardClick,
            horizontalPadding = 12.dp,
            verticalPadding = 4.dp,
            fontSizeSp = 11f,
            letterSpacingSp = 1.1f
        )
    }
}

@Composable
private fun TrendingRankedTrackRow(
    rank: Int,
    song: Song,
    index: Int,
    isPlaying: Boolean,
    isFavorite: Boolean,
    isVisible: Boolean,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pillShape = RoundedCornerShape(DeepDescentTokens.RowPillRadius)
    val fallbackGrad = DeepDescentTokens.CoverGradients[index % DeepDescentTokens.CoverGradients.size]

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp)
            .deepDescentSwim(index = index, isVisible = isVisible)
            .height(56.dp)
            .clip(pillShape)
            .background(if (isPlaying) Color(0x1FFFFFFF) else DeepDescentTokens.GlassFill)
            .border(
                width = 1.dp,
                color = if (isPlaying) DeepDescentTokens.AccentTeal else DeepDescentTokens.GlassBorderSubtle,
                shape = pillShape
            )
            .clickable(onClick = onClick)
            .padding(start = 8.dp, end = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Rank bubble
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .border(1.5.dp, DeepDescentTokens.RankBubbleBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = String.format("%02d", rank),
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = if (isPlaying) DeepDescentTokens.AccentTeal else DeepDescentTokens.TextPrimary
            )
        }

        // 40dp art
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Brush.linearGradient(fallbackGrad)),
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
                    tint = DeepDescentTokens.TextPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.title,
                style = DeepDescentTokens.ItemTitleStyle.copy(
                    color = if (isPlaying) DeepDescentTokens.AccentTeal else DeepDescentTokens.TextPrimary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = song.artist,
                style = DeepDescentTokens.ItemSubtitleStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (isPlaying) {
            DeepDescentEqBars(isPlaying = true, isVisible = isVisible)
        }

        IconButton(
            onClick = onFavoriteClick,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = "Favorite",
                tint = if (isFavorite) DeepDescentTokens.AccentViolet else DeepDescentTokens.ChipText,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun DeepPlaylistCard(
    playlist: Playlist,
    index: Int,
    isVisible: Boolean,
    onClick: () -> Unit
) {
    val cardShape = RoundedCornerShape(DeepDescentTokens.CardRadius)
    val fallbackGrad = DeepDescentTokens.CoverGradients[(index + 5) % DeepDescentTokens.CoverGradients.size]

    Column(
        modifier = Modifier
            .width(168.dp)
            .deepDescentBob(index = index, isVisible = isVisible, delayStepMs = 2000)
            .clip(cardShape)
            .background(DeepDescentTokens.GlassCardFill)
            .border(1.dp, DeepDescentTokens.GlassBorder, cardShape)
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(fallbackGrad)),
            contentAlignment = Alignment.Center
        ) {
            val coverUrl = playlist.coverPath ?: playlist.songs.firstOrNull { it.artworkUrl != null }?.artworkUrl
            if (!coverUrl.isNullOrEmpty()) {
                AsyncImage(
                    model = coverUrl,
                    contentDescription = playlist.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = Icons.Default.MusicNote,
                    contentDescription = null,
                    tint = DeepDescentTokens.TextPrimary,
                    modifier = Modifier.size(34.dp)
                )
            }

            DeepDescentPlayButton(
                onClick = onClick,
                size = 36.dp,
                iconSize = 18.dp,
                violetColor = DeepDescentTokens.AccentViolet,
                showRipple = false,
                isVisible = isVisible,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = playlist.name,
            style = DeepDescentTokens.ItemTitleStyle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "${playlist.songs.size} tracks",
            style = DeepDescentTokens.ItemSubtitleStyle,
            maxLines = 1
        )
    }
}

@Composable
private fun TopArtistBubbleCard(
    stat: ArtistStat,
    index: Int,
    diameter: Dp,
    isDuplicatePoster: Boolean,
    isVisible: Boolean,
    onClick: () -> Unit
) {
    var resolvedArtistPhoto by remember(stat.name) { mutableStateOf<String?>(null) }

    LaunchedEffect(stat.name) {
        val candidates = runCatching { OnlineMusicService.searchArtists(stat.name) }.getOrDefault(emptyList())
        val exact = candidates.firstOrNull {
            it.name.equals(stat.name, ignoreCase = true) && !it.artworkUrl.isNullOrBlank()
        }
        resolvedArtistPhoto = exact?.artworkUrl
    }

    val displayImageUrl = resolvedArtistPhoto ?: if (!isDuplicatePoster) stat.artworkUrl else null
    val initials = remember(stat.name) {
        stat.name.trim()
            .split(Regex("\\s+"))
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "?" }
    }

    val bubbleColors = listOf(Color(0xFF5B6FBF), Color(0xFFC77A52), Color(0xFF4C8F86))
    val bubbleTone = bubbleColors[index % bubbleColors.size]
    val durationMs = 5000 + (index % 3) * 1000 // Varied 5s, 6s, 7s

    Column(
        modifier = Modifier
            .width(diameter)
            .deepDescentBob(
                index = index,
                isVisible = isVisible,
                durationMs = durationMs,
                delayStepMs = 1000
            )
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(diameter)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(bubbleTone, DeepDescentTokens.PortholeInnerRing)
                    )
                )
                .border(2.dp, DeepDescentTokens.GlassBorderStrong, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (!displayImageUrl.isNullOrEmpty()) {
                AsyncImage(
                    model = displayImageUrl,
                    contentDescription = stat.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(
                    text = initials,
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (diameter.value * 0.25f).sp,
                    color = Color.White
                )
            }

            // Glass bubble highlight dot at top-left (30% x, 25% y)
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.55f),
                    radius = size.minDimension * 0.08f,
                    center = Offset(size.width * 0.30f, size.height * 0.25f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stat.name,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = DeepDescentTokens.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "${stat.plays} plays",
            style = DeepDescentTokens.ItemSubtitleStyle,
            maxLines = 1
        )
    }
}

@Composable
private fun DeepRecentTile(
    song: Song,
    index: Int,
    isPlaying: Boolean,
    isVisible: Boolean,
    onClick: () -> Unit
) {
    val fallbackGrad = DeepDescentTokens.CoverGradients[(index + 1) % DeepDescentTokens.CoverGradients.size]
    Column(
        modifier = Modifier
            .width(104.dp)
            .deepDescentBob(index = index, isVisible = isVisible)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(104.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.linearGradient(fallbackGrad)),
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
                    imageVector = Icons.Default.History,
                    contentDescription = null,
                    tint = DeepDescentTokens.TextPrimary,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = song.title,
            style = DeepDescentTokens.ItemTitleStyle.copy(
                color = if (isPlaying) DeepDescentTokens.AccentTeal else DeepDescentTokens.TextPrimary
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = song.artist,
            style = DeepDescentTokens.ItemSubtitleStyle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DeepWideTile(
    title: String,
    subtitle: String,
    artworkUrl: String?,
    fallbackIndex: Int,
    index: Int,
    isVisible: Boolean,
    onClick: () -> Unit
) {
    val fallbackGrad = DeepDescentTokens.CoverGradients[fallbackIndex % DeepDescentTokens.CoverGradients.size]
    Column(
        modifier = Modifier
            .width(168.dp)
            .deepDescentBob(index = index, isVisible = isVisible)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .width(168.dp)
                .height(110.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.linearGradient(fallbackGrad)),
            contentAlignment = Alignment.Center
        ) {
            if (!artworkUrl.isNullOrEmpty()) {
                AsyncImage(
                    model = artworkUrl,
                    contentDescription = title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    imageVector = Icons.Default.MusicNote,
                    contentDescription = null,
                    tint = DeepDescentTokens.TextPrimary,
                    modifier = Modifier.size(34.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = title,
            style = DeepDescentTokens.ItemTitleStyle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = subtitle,
            style = DeepDescentTokens.ItemSubtitleStyle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SeabedTrackRow(
    song: Song,
    isPlaying: Boolean,
    isFavorite: Boolean,
    fallbackIndex: Int,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onMoreClick: () -> Unit
) {
    val fallbackGrad = DeepDescentTokens.CoverGradients[fallbackIndex % DeepDescentTokens.CoverGradients.size]
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp)
            .height(56.dp)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Brush.linearGradient(fallbackGrad)),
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
                    tint = DeepDescentTokens.TextPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.title,
                style = DeepDescentTokens.ItemTitleStyle.copy(
                    color = if (isPlaying) DeepDescentTokens.AccentTeal else DeepDescentTokens.TextPrimary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = song.artist,
                style = DeepDescentTokens.ItemSubtitleStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        IconButton(
            onClick = onFavoriteClick,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = "Favorite",
                tint = if (isFavorite) DeepDescentTokens.AccentViolet else DeepDescentTokens.ChipText,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
