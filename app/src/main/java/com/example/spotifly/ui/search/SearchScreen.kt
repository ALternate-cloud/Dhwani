package com.example.spotifly.ui.search

import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import com.example.spotifly.theme.DeepDescentTokens
import com.example.spotifly.theme.InterFontFamily
import com.example.spotifly.theme.LocalReduceMotion
import com.example.spotifly.theme.SpaceGroteskFontFamily
import com.example.spotifly.ui.components.DeepDescentBubbles
import com.example.spotifly.ui.components.DeepDescentChip
import com.example.spotifly.ui.components.DeepDescentEaseOut
import com.example.spotifly.ui.components.DeepDescentRays
import com.example.spotifly.ui.components.deepDescentBob
import com.example.spotifly.ui.components.phaseFor
import com.example.spotifly.ui.components.rememberDeepDescentClockMs
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.spotifly.data.catalog.LibraryGrouping
import com.example.spotifly.data.catalog.SearchSuggestions
import com.example.spotifly.data.catalog.TrackMatching
import com.example.spotifly.data.online.DiscoveryService
import com.example.spotifly.data.online.LyricSearchMatch
import com.example.spotifly.data.online.OnlineMusicService
import com.example.spotifly.model.Album
import com.example.spotifly.model.Artist
import com.example.spotifly.model.DownloadStatus
import com.example.spotifly.model.PlaybackState
import com.example.spotifly.model.Playlist
import com.example.spotifly.model.Song
import com.example.spotifly.theme.SpotifyBackground
import com.example.spotifly.theme.SpotifyCard
import com.example.spotifly.theme.SpotifyElevated
import com.example.spotifly.theme.SpotifyGreen
import com.example.spotifly.theme.SpotifyGreenBright
import com.example.spotifly.theme.SpotifyTextSecondary
import com.example.spotifly.theme.SpotifyWhite
import com.example.spotifly.theme.Glassmorphism
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import com.example.spotifly.ui.components.TrackItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.withContext
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.spotifly.theme.SpotifyBlack

private data class BrowseCategory(
    val title: String,
    val color: Color
)

private val categories = listOf(
    BrowseCategory("Pop", Color(0xFFE1306C)),
    BrowseCategory("Hip-Hop", Color(0xFFBC2A8D)),
    BrowseCategory("Rock", Color(0xFFC13584)),
    BrowseCategory("Electronic", Color(0xFF5851DB)),
    BrowseCategory("Chill", Color(0xFF405DE6)),
    BrowseCategory("Indie", Color(0xFF2E7D32)),
    BrowseCategory("Workout", Color(0xFFE65100)),
    BrowseCategory("Focus", Color(0xFF455A64))
)

private val filters = listOf("All", "Songs", "Lyrics", "Albums", "Artists", "Playlists", "Device")

@Composable
fun SearchScreen(
    playbackState: PlaybackState,
    favorites: Set<String>,
    localSongs: List<Song>,
    modifier: Modifier = Modifier,
    favoriteSongs: List<Song> = emptyList(),
    recentSearches: List<String> = emptyList(),
    downloadStatus: Map<String, DownloadStatus> = emptyMap(),
    playlists: List<Playlist> = emptyList(),
    onSongClick: (Song) -> Unit,
    onPlayQueue: (List<Song>, Int) -> Unit = { _, _ -> },
    onFavoriteClick: (Song) -> Unit,
    onTrackMoreClick: ((Song) -> Unit)? = null,
    onOpenAlbum: (Album) -> Unit = {},
    onOpenArtist: (Artist) -> Unit = {},
    onOpenPodcasts: () -> Unit = {},
    onOpenExplore: () -> Unit = {},
    onAddSearchQuery: (String) -> Unit = {},
    onRemoveSearchQuery: (String) -> Unit = {},
    onClearSearchHistory: () -> Unit = {},
    offlineMode: Boolean = false,
    isVisible: Boolean = true,
    initialQuery: String? = null,
    onInitialQueryConsumed: () -> Unit = {},
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }
    var trackResults by remember { mutableStateOf<List<Song>>(emptyList()) }
    var albumResults by remember { mutableStateOf<List<Album>>(emptyList()) }
    var artistResults by remember { mutableStateOf<List<Artist>>(emptyList()) }
    var lyricResults by remember { mutableStateOf<List<LyricSearchMatch>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var isSearchingLyrics by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var searchJob by remember { mutableStateOf<Job?>(null) }

    fun performSearch(query: String, activeFilter: String = selectedFilter) {
        searchJob?.cancel()
        if (query.isBlank()) {
            trackResults = emptyList()
            albumResults = emptyList()
            artistResults = emptyList()
            lyricResults = emptyList()
            isSearching = false
            isSearchingLyrics = false
            return
        }

        searchJob = coroutineScope.launch {
            isSearching = true
            val isMultiWord = query.trim().split(Regex("\\s+")).size >= 4
            val shouldSearchLyrics = !offlineMode && (activeFilter == "Lyrics" || (activeFilter == "All" && isMultiWord))
            isSearchingLyrics = shouldSearchLyrics
            delay(350) // Debounce typing

            val matchingLocal = localSongs.filter { LibraryGrouping.matches(it, query) }
            // Offline mode must not touch the network, so the catalogue legs are
            // skipped entirely and only downloaded/device tracks are searched.
            if (offlineMode) {
                trackResults = matchingLocal.distinctBy { it.id }
                albumResults = LibraryGrouping.albums(matchingLocal).distinctBy { it.id }
                artistResults = LibraryGrouping.artists(matchingLocal).distinctBy { it.id }
                lyricResults = emptyList()
                isSearching = false
                isSearchingLyrics = false
                return@launch
            }

            if (activeFilter == "Lyrics") {
                val matches = runCatching { DiscoveryService.searchByLyrics(query) }.getOrDefault(emptyList())
                lyricResults = matches
                if (matches.isNotEmpty()) {
                    trackResults = matches.map { it.song }
                }
                isSearchingLyrics = false
                isSearching = false
                return@launch
            }

            val (onlineTracks, onlineAlbums, onlineArtists, onlineLyrics) = coroutineScope {
                val tracks = async {
                    val songs = OnlineMusicService.searchSongs(query) { partial ->
                        withContext(Dispatchers.Main) {
                            trackResults = (matchingLocal + partial).distinctBy { it.id }
                            isSearching = false
                        }
                    }
                    trackResults = (matchingLocal + songs).distinctBy { it.id }
                    isSearching = false
                    songs
                }
                val albums = async { runCatching { OnlineMusicService.searchAlbums(query) }.getOrDefault(emptyList()) }
                val artists = async { runCatching { OnlineMusicService.searchArtists(query) }.getOrDefault(emptyList()) }
                val lyrics = async {
                    if (shouldSearchLyrics) {
                        runCatching { DiscoveryService.searchByLyrics(query) }.getOrDefault(emptyList())
                    } else emptyList()
                }
                val t = tracks.await()
                val a = albums.await()
                val ar = artists.await()
                val l = lyrics.await()
                isSearchingLyrics = false
                listOf(t, a, ar, l)
            }

            @Suppress("UNCHECKED_CAST")
            trackResults = (matchingLocal + (onlineTracks as List<Song>)).distinctBy { it.id }
            @Suppress("UNCHECKED_CAST")
            albumResults = (LibraryGrouping.albums(matchingLocal) + (onlineAlbums as List<Album>)).distinctBy { it.id }
            @Suppress("UNCHECKED_CAST")
            artistResults = (LibraryGrouping.artists(matchingLocal) + (onlineArtists as List<Artist>)).distinctBy { it.id }
            @Suppress("UNCHECKED_CAST")
            lyricResults = onlineLyrics as List<LyricSearchMatch>
            isSearching = false
            isSearchingLyrics = false
        }
    }

    // spotifly://search?q= opens the tab with the query already running.
    LaunchedEffect(initialQuery) {
        val query = initialQuery?.trim().orEmpty()
        if (query.isBlank()) return@LaunchedEffect
        searchQuery = query
        onAddSearchQuery(query)
        performSearch(query)
        onInitialQueryConsumed()
    }

    // Voice search: speak a song, artist or genre and it fills + runs the search
    val voiceSearchLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val spokenText = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
        if (!spokenText.isNullOrBlank()) {
            searchQuery = spokenText
            onAddSearchQuery(spokenText.trim())
            performSearch(spokenText)
        } else {
            Toast.makeText(context, "Didn't catch that — try again", Toast.LENGTH_SHORT).show()
        }
    }

    fun launchVoiceSearch() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Search songs, artists or albums")
        }
        try {
            voiceSearchLauncher.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Voice search isn't available on this device", Toast.LENGTH_SHORT).show()
        }
    }

    // Local-only autocomplete: recent searches first, then library artists/titles.
    val suggestions = remember(searchQuery, recentSearches, localSongs) {
        SearchSuggestions.build(searchQuery, localSongs, recentSearches)
    }

    val matchingPlaylists = remember(searchQuery, playlists) {
        if (searchQuery.isBlank()) emptyList()
        else playlists.filter {
            it.name.contains(searchQuery.trim(), ignoreCase = true) ||
                it.description.contains(searchQuery.trim(), ignoreCase = true)
        }
    }

    val reduceMotion = LocalReduceMotion.current
    val sonarClockMs = rememberDeepDescentClockMs(isVisible = isVisible, enabled = !reduceMotion)
    val accentTeal = DeepDescentTokens.AccentTeal

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DeepDescentTokens.DepthGradientBrush)
    ) {
        DeepDescentRays(height = 420.dp, alpha = 0.08f, isVisible = isVisible)
        DeepDescentBubbles(isVisible = isVisible)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Search",
                style = DeepDescentTokens.ScreenTitleStyle
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Search bar with 3 Sonar outline pills behind it
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                contentAlignment = Alignment.Center
            ) {
                // 3 Sonar pills: 1x1 -> 1.25x2.2, opacity 0.7 -> 0, 3s ease-out, staggered 1s
                Canvas(modifier = Modifier.matchParentSize()) {
                    val stroke = Stroke(width = 1.5.dp.toPx())
                    val r = 26.dp.toPx()
                    for (i in 0 until 3) {
                        val p = if (reduceMotion) 0f else DeepDescentEaseOut.transform(
                            phaseFor(sonarClockMs, periodMs = 3000, delayMs = i * 1000)
                        )
                        val alpha = if (reduceMotion) 0f else 0.70f * (1f - p)
                        if (alpha <= 0.01f) continue
                        val sx = 1f + 0.25f * p
                        val sy = 1f + 1.20f * p
                        val w = size.width * sx
                        val h = size.height * sy
                        drawRoundRect(
                            color = accentTeal.copy(alpha = alpha),
                            topLeft = Offset((size.width - w) / 2f, (size.height - h) / 2f),
                            size = Size(w, h),
                            cornerRadius = CornerRadius(r * sy, r * sy),
                            style = stroke
                        )
                    }
                }

                // Pre-rendered teal glow + Search bar
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            drawRoundRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        accentTeal.copy(alpha = 0.35f),
                                        Color.Transparent
                                    ),
                                    center = center,
                                    radius = size.maxDimension * 0.6f
                                ),
                                topLeft = Offset(-6.dp.toPx(), -6.dp.toPx()),
                                size = Size(size.width + 12.dp.toPx(), size.height + 12.dp.toPx()),
                                cornerRadius = CornerRadius(30.dp.toPx(), 30.dp.toPx())
                            )
                        }
                        .clip(RoundedCornerShape(26.dp))
                        .background(DeepDescentTokens.SearchBarBackground)
                        .border(1.5.dp, DeepDescentTokens.AccentTeal, RoundedCornerShape(26.dp))
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = DeepDescentTokens.AccentTeal,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = if (selectedFilter == "Lyrics") "Type a lyric phrase…" else "Search songs, artists, albums",
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 15.sp,
                                color = DeepDescentTokens.TextSubtext.copy(alpha = 0.7f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = {
                                searchQuery = it
                                performSearch(it)
                            },
                            singleLine = true,
                            textStyle = TextStyle(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 15.sp,
                                color = DeepDescentTokens.TextPrimary
                            ),
                            cursorBrush = SolidColor(DeepDescentTokens.AccentTeal),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    if (searchQuery.isNotBlank()) {
                                        onAddSearchQuery(searchQuery.trim())
                                    }
                                }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (searchQuery.isEmpty()) {
                        IconButton(onClick = { launchVoiceSearch() }, modifier = Modifier.size(32.dp)) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "Voice search",
                                tint = DeepDescentTokens.AccentTeal,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    } else {
                        IconButton(
                            onClick = {
                                searchQuery = ""
                                trackResults = emptyList()
                                albumResults = emptyList()
                                artistResults = emptyList()
                                lyricResults = emptyList()
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear",
                                tint = DeepDescentTokens.TextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

        if (suggestions.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                suggestions.forEach { suggestion ->
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Glassmorphism.subtleGlassFill)
                            .border(1.dp, Glassmorphism.specularBorderBrush, RoundedCornerShape(16.dp))
                            .clickable {
                                searchQuery = suggestion
                                onAddSearchQuery(suggestion)
                                performSearch(suggestion)
                            }
                            .padding(horizontal = 11.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = SpotifyTextSecondary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = suggestion,
                            color = SpotifyWhite,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Deep Descent Category Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filters.forEach { filter ->
                val isSelected = selectedFilter == filter
                DeepDescentChip(
                    text = filter,
                    selected = isSelected,
                    onClick = {
                        selectedFilter = filter
                        if (filter == "Lyrics" && searchQuery.isNotBlank() && lyricResults.isEmpty()) {
                            performSearch(searchQuery, "Lyrics")
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (offlineMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(SpotifyCard)
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.WifiOff,
                    contentDescription = null,
                    tint = SpotifyTextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Offline mode: searching downloaded and device tracks only",
                    color = SpotifyTextSecondary,
                    fontSize = 12.sp
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (searchQuery.isBlank()) {
            IdleSearchContent(
                recentSearches = recentSearches,
                isVisible = isVisible,
                onQueryClick = { query ->
                    searchQuery = query
                    onAddSearchQuery(query)
                    performSearch(query)
                },
                onRemoveSearchQuery = onRemoveSearchQuery,
                onClearSearchHistory = onClearSearchHistory,
                onOpenPodcasts = onOpenPodcasts,
                onOpenExplore = onOpenExplore,
                onTryLyricSearch = { samplePhrase ->
                    selectedFilter = "Lyrics"
                    searchQuery = samplePhrase
                    performSearch(samplePhrase, "Lyrics")
                }
            )
        } else if ((isSearching || (selectedFilter == "Lyrics" && isSearchingLyrics)) &&
            trackResults.isEmpty() && albumResults.isEmpty() && artistResults.isEmpty() && lyricResults.isEmpty()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 120.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = SpotifyGreen)
                    if (selectedFilter == "Lyrics") {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Matching lyric lines…",
                            color = SpotifyTextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        } else {
            SearchResultsContent(
                query = searchQuery,
                filter = selectedFilter,
                tracks = trackResults,
                albums = albumResults,
                artists = artistResults,
                playlists = matchingPlaylists,
                lyricMatches = lyricResults,
                isSearchingLyrics = isSearchingLyrics,
                playbackState = playbackState,
                favorites = favorites,
                favoriteSongs = favoriteSongs,
                downloadStatus = downloadStatus,
                suggestions = suggestions,
                onSongClick = { song ->
                    onAddSearchQuery(searchQuery.trim())
                    onSongClick(song)
                },
                onPlayQueue = onPlayQueue,
                onFavoriteClick = onFavoriteClick,
                onTrackMoreClick = onTrackMoreClick,
                onOpenAlbum = onOpenAlbum,
                onOpenArtist = onOpenArtist,
                onPlayPlaylist = { playlist ->
                    onAddSearchQuery(searchQuery.trim())
                    onPlayQueue(playlist.songs, 0)
                },
                onSuggestionClick = { suggestion ->
                    searchQuery = suggestion
                    onAddSearchQuery(suggestion)
                    performSearch(suggestion)
                }
            )
        }
    }
    }
}

@Composable
private fun IdleSearchContent(
    recentSearches: List<String>,
    isVisible: Boolean = true,
    onQueryClick: (String) -> Unit,
    onRemoveSearchQuery: (String) -> Unit,
    onClearSearchHistory: () -> Unit,
    onOpenPodcasts: () -> Unit = {},
    onOpenExplore: () -> Unit = {},
    onTryLyricSearch: (String) -> Unit = {}
) {
    LazyColumn(
        contentPadding = PaddingValues(bottom = 148.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Explore Curved Disc Carousel entry card
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(DeepDescentTokens.GlassFill)
                    .border(1.dp, DeepDescentTokens.GlassBorder, RoundedCornerShape(24.dp))
                    .clickable(onClick = onOpenExplore)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(DeepDescentTokens.ChipSelectedFill)
                        .border(1.dp, DeepDescentTokens.AccentTeal.copy(alpha = 0.65f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Explore,
                        contentDescription = null,
                        tint = DeepDescentTokens.AccentTeal,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Explore",
                        style = DeepDescentTokens.ItemTitleStyle.copy(fontSize = 16.sp)
                    )
                    Text(
                        text = "Spin the curved disc carousel",
                        style = DeepDescentTokens.ItemSubtitleStyle.copy(fontSize = 12.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "Open",
                    fontFamily = InterFontFamily,
                    color = DeepDescentTokens.AccentTeal,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        if (recentSearches.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent dives",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = DeepDescentTokens.TextPrimary
                    )
                    TextButton(onClick = onClearSearchHistory) {
                        Text(
                            text = "Clear all",
                            fontFamily = InterFontFamily,
                            color = DeepDescentTokens.TextSubtext,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    items(recentSearches.take(6)) { query ->
                        DeepDescentChip(
                            text = query,
                            selected = false,
                            onClick = { onQueryClick(query) }
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Dive into",
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = DeepDescentTokens.TextPrimary,
                modifier = Modifier.padding(vertical = 10.dp)
            )
        }

        // Podcasts Frosted Glass Banner
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(16.dp, RoundedCornerShape(16.dp), ambientColor = Color.Black)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xE01E3264),
                                Color(0xAA122045),
                                Color(0xD00A1428)
                            )
                        )
                    )
                    .border(1.2.dp, Glassmorphism.specularBorderBrush, RoundedCornerShape(16.dp))
                    .clickable { onOpenPodcasts() }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = null,
                    tint = SpotifyWhite,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Podcasts",
                        color = SpotifyWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Search shows, follow them, resume episodes",
                        color = SpotifyWhite.copy(alpha = 0.75f),
                        fontSize = 12.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Search by Lyrics Frosted Glass Discovery Card
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(DeepDescentTokens.GlassFill)
                    .border(1.dp, DeepDescentTokens.GlassBorder, RoundedCornerShape(20.dp))
                    .clickable { onTryLyricSearch("I'm working late cause I'm a singer") }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.FormatQuote,
                    contentDescription = null,
                    tint = DeepDescentTokens.AccentTeal,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Search by Lyrics",
                        style = DeepDescentTokens.ItemTitleStyle.copy(fontSize = 16.sp)
                    )
                    Text(
                        text = "Find songs by typing any memorable lyric phrase",
                        style = DeepDescentTokens.ItemSubtitleStyle.copy(fontSize = 12.sp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // Dive into 2-column genre tiles (168 x 92dp, gradient fill, vinyl-disc circle, Bob)
        itemsIndexed(categories.chunked(2)) { rowIdx, rowCategories ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                rowCategories.forEachIndexed { colIdx, category ->
                    val tileIdx = rowIdx * 2 + colIdx
                    val gradColors = DeepDescentTokens.CoverGradients[tileIdx % DeepDescentTokens.CoverGradients.size]
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(92.dp)
                            .deepDescentBob(
                                index = tileIdx,
                                isVisible = isVisible,
                                delayStepMs = 700,
                                yDeltaDp = 6f
                            )
                            .clip(RoundedCornerShape(20.dp))
                            .background(Brush.linearGradient(gradColors))
                            .border(1.dp, DeepDescentTokens.GlassBorder, RoundedCornerShape(20.dp))
                            .clickable { onQueryClick(category.title) }
                    ) {
                        Text(
                            text = category.title,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = DeepDescentTokens.TextPrimary,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(14.dp)
                        )

                        // Vinyl-disc circle in bottom-right corner
                        Canvas(
                            modifier = Modifier
                                .size(60.dp)
                                .align(Alignment.BottomEnd)
                                .offset(x = 14.dp, y = 14.dp)
                        ) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    0.00f to Color.White.copy(alpha = 0.40f),
                                    0.24f to Color.White.copy(alpha = 0.40f),
                                    0.26f to Color.Black.copy(alpha = 0.35f),
                                    1.00f to Color.Black.copy(alpha = 0.35f)
                                )
                            )
                            drawCircle(
                                color = Color.White.copy(alpha = 0.60f),
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }
                    }
                }
                if (rowCategories.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun SearchResultsContent(
    query: String,
    filter: String,
    tracks: List<Song>,
    albums: List<Album>,
    artists: List<Artist>,
    playlists: List<Playlist>,
    lyricMatches: List<LyricSearchMatch> = emptyList(),
    isSearchingLyrics: Boolean = false,
    playbackState: PlaybackState,
    favorites: Set<String>,
    favoriteSongs: List<Song> = emptyList(),
    downloadStatus: Map<String, DownloadStatus>,
    suggestions: List<String>,
    onSongClick: (Song) -> Unit,
    onPlayQueue: (List<Song>, Int) -> Unit,
    onFavoriteClick: (Song) -> Unit,
    onTrackMoreClick: ((Song) -> Unit)?,
    onOpenAlbum: (Album) -> Unit,
    onOpenArtist: (Artist) -> Unit,
    onPlayPlaylist: (Playlist) -> Unit,
    onSuggestionClick: (String) -> Unit
) {
    val isLyricsMode = filter == "Lyrics"
    val visibleTracks = when (filter) {
        "Lyrics", "Albums", "Artists", "Playlists" -> emptyList()
        "Device" -> tracks.filter { it.isLocal }
        else -> tracks
    }
    val visibleLyricMatches = if (isLyricsMode) {
        lyricMatches
    } else if (filter == "All") {
        lyricMatches.filter { !it.matchedSnippet.isNullOrBlank() }.take(3)
    } else emptyList()

    val visibleAlbums = if (filter == "All" || filter == "Albums") albums else emptyList()
    val visibleArtists = if (filter == "All" || filter == "Artists") artists else emptyList()
    val visiblePlaylists = if (filter == "All" || filter == "Playlists") playlists else emptyList()

    val hasAnything = visibleTracks.isNotEmpty() || visibleLyricMatches.isNotEmpty() ||
        visibleAlbums.isNotEmpty() || visibleArtists.isNotEmpty() || visiblePlaylists.isNotEmpty()

    if (!hasAnything && isLyricsMode && isSearchingLyrics) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 120.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = SpotifyGreen)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Matching lyric lines…",
                    color = SpotifyTextSecondary,
                    fontSize = 12.sp
                )
            }
        }
        return
    }

    if (!hasAnything) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 148.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No results found for '$query'",
                        color = SpotifyWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Check the spelling or try another keyword",
                        color = SpotifyTextSecondary,
                        fontSize = 13.sp
                    )
                }
            }

            if (suggestions.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(22.dp))
                    Text(
                        text = "Suggestions",
                        color = SpotifyTextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
                items(suggestions) { suggestion ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onSuggestionClick(suggestion) }
                            .padding(vertical = 9.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = SpotifyGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = suggestion, color = SpotifyWhite, fontSize = 14.sp)
                    }
                }
            }
        }
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 148.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Top result comes first, exactly like the original's ranked card
        if (filter == "All" && tracks.isNotEmpty()) {
            item {
                Text(
                    text = "Top result",
                    color = SpotifyWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 10.dp)
                )
            }
            item {
                TopResultCard(
                    song = tracks.first(),
                    isPlaying = playbackState.currentSong?.id == tracks.first().id,
                    onClick = { onSongClick(tracks.first()) },
                    onPlay = { onSongClick(tracks.first()) }
                )
            }
        }

        if (visibleLyricMatches.isNotEmpty()) {
            item {
                SectionHeader(if (isLyricsMode) "Songs matching lyrics" else "Lyric matches")
            }
            itemsIndexed(
                visibleLyricMatches,
                key = { idx, m -> "lyric_${m.song.id}_$idx" }
            ) { _, match ->
                LyricMatchCard(
                    match = match,
                    isPlaying = playbackState.currentSong?.id == match.song.id,
                    isFavorite = TrackMatching.isSongFavorited(match.song, favorites, favoriteSongs),
                    isDownloaded = downloadStatus[match.song.id] == DownloadStatus.DOWNLOADED || match.song.isDownloaded,
                    isDownloading = downloadStatus[match.song.id] == DownloadStatus.DOWNLOADING,
                    onClick = { onSongClick(match.song) },
                    onFavoriteClick = { onFavoriteClick(match.song) },
                    onMoreClick = { onTrackMoreClick?.invoke(match.song) }
                )
                Spacer(modifier = Modifier.height(6.dp))
            }
        }

        if (visibleTracks.isNotEmpty()) {
            item {
                SectionHeader(if (filter == "Device") "On this device" else "Songs")
            }
            itemsIndexed(visibleTracks) { index, song ->
                TrackItem(
                    song = song,
                    isPlaying = playbackState.currentSong?.id == song.id,
                    isFavorite = TrackMatching.isSongFavorited(song, favorites, favoriteSongs),
                    isDownloaded = downloadStatus[song.id] == DownloadStatus.DOWNLOADED || song.isDownloaded,
                    isDownloading = downloadStatus[song.id] == DownloadStatus.DOWNLOADING,
                    onClick = { onSongClick(song) },
                    onFavoriteClick = { onFavoriteClick(song) },
                    onMoreClick = { onTrackMoreClick?.invoke(song) }
                )
            }
        }

        if (visibleArtists.isNotEmpty()) {
            item { SectionHeader("Artists") }
            items(visibleArtists, key = { it.id }) { artist ->
                EntityRow(
                    title = artist.name,
                    subtitle = "${artist.trackCount} songs",
                    artworkUrl = artist.artworkUrl,
                    isCircle = true,
                    onClick = { onOpenArtist(artist) }
                )
            }
        }

        if (visibleAlbums.isNotEmpty()) {
            item { SectionHeader("Albums") }
            items(visibleAlbums, key = { it.id }) { album ->
                EntityRow(
                    title = album.title,
                    subtitle = buildString {
                        append(album.displayArtist)
                        if (album.year > 0) append(" • ${album.year}")
                    },
                    artworkUrl = album.artworkUrl,
                    isCircle = false,
                    onClick = { onOpenAlbum(album) }
                )
            }
        }

        if (visiblePlaylists.isNotEmpty()) {
            item { SectionHeader("Your playlists") }
            items(visiblePlaylists, key = { it.id }) { playlist ->
                EntityRow(
                    title = playlist.name,
                    subtitle = "${playlist.songs.size} songs",
                    artworkUrl = playlist.songs.firstOrNull()?.artworkUrl,
                    isCircle = false,
                    trailingIcon = true,
                    onClick = { onPlayPlaylist(playlist) }
                )
            }
        }
    }
}

@Composable
private fun LyricMatchCard(
    match: LyricSearchMatch,
    isPlaying: Boolean,
    isFavorite: Boolean,
    isDownloaded: Boolean,
    isDownloading: Boolean,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onMoreClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Glassmorphism.darkGlassBrush)
            .border(1.dp, Glassmorphism.accentGlassBorderBrush(SpotifyGreen), RoundedCornerShape(14.dp))
    ) {
        TrackItem(
            song = match.song,
            isPlaying = isPlaying,
            isFavorite = isFavorite,
            isDownloaded = isDownloaded,
            isDownloading = isDownloading,
            onClick = onClick,
            onFavoriteClick = onFavoriteClick,
            onMoreClick = onMoreClick
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.FormatQuote,
                contentDescription = null,
                tint = SpotifyGreenBright,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (!match.matchedSnippet.isNullOrBlank()) {
                    "“${match.matchedSnippet}”"
                } else {
                    "Matched via lyric catalog index"
                },
                color = if (!match.matchedSnippet.isNullOrBlank()) SpotifyGreenBright else SpotifyTextSecondary,
                fontSize = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text,
        color = SpotifyWhite,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 18.dp, bottom = 8.dp)
    )
}

@Composable
private fun TopResultCard(
    song: Song,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onPlay: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(SpotifyCard)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(SpotifyElevated),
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
                    tint = SpotifyTextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.title,
                color = if (isPlaying) SpotifyGreen else SpotifyWhite,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = buildString {
                    append(song.artist)
                    if (song.album.isNotBlank()) append(" • ${song.album}")
                },
                color = SpotifyTextSecondary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(SpotifyGreen)
                .clickable(onClick = onPlay),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Play",
                tint = SpotifyBlack,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@Composable
private fun EntityRow(
    title: String,
    subtitle: String,
    artworkUrl: String?,
    isCircle: Boolean,
    onClick: () -> Unit,
    trailingIcon: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(if (isCircle) CircleShape else RoundedCornerShape(6.dp))
                .background(SpotifyCard),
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
                    imageVector = if (isCircle) Icons.Default.Person else Icons.AutoMirrored.Filled.QueueMusic,
                    contentDescription = null,
                    tint = SpotifyTextSecondary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = SpotifyWhite,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                color = SpotifyTextSecondary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (trailingIcon) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Play",
                tint = SpotifyGreen,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
