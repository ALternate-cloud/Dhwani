package com.example.spotifly.ui.library

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import com.example.spotifly.theme.DeepDescentTokens
import com.example.spotifly.theme.InterFontFamily
import com.example.spotifly.theme.LocalMotion3DEnabled
import com.example.spotifly.theme.LocalReduceMotion
import com.example.spotifly.theme.SpaceGroteskFontFamily
import com.example.spotifly.ui.components.DeepDescentBubbles
import com.example.spotifly.ui.components.DeepDescentChip
import com.example.spotifly.ui.components.DeepDescentRays
import com.example.spotifly.ui.components.deepDescentSwim
import com.example.spotifly.ui.components.pingPongEased
import com.example.spotifly.ui.components.rememberDeepDescentClockMs
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.spotifly.data.catalog.LibraryGrouping
import com.example.spotifly.data.catalog.LibrarySort
import com.example.spotifly.data.catalog.LibrarySorting
import com.example.spotifly.data.catalog.PlaylistListSort
import com.example.spotifly.model.Album
import com.example.spotifly.model.Artist
import com.example.spotifly.model.DownloadStatus
import com.example.spotifly.model.LibraryLayout
import com.example.spotifly.model.PlaybackState
import com.example.spotifly.model.Playlist
import com.example.spotifly.model.Song
import com.example.spotifly.theme.SpotifyBackground
import com.example.spotifly.theme.SpotifyCard
import com.example.spotifly.theme.SpotifyElevated
import com.example.spotifly.theme.SpotifyGreen
import com.example.spotifly.theme.SpotifyTextSecondary
import com.example.spotifly.theme.SpotifyWhite
import com.example.spotifly.theme.SpotifyGreenBright
import com.example.spotifly.theme.Glassmorphism
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.draw.shadow
import com.example.spotifly.ui.components.TrackItem
import java.io.File
import com.example.spotifly.theme.SpotifyBlack
import com.example.spotifly.theme.SpotifyScrim

private val libraryTabs = listOf(
    "Playlists",
    "Liked Songs",
    "Albums",
    "Artists",
    "Downloaded",
    "Device"
)

@Composable
fun LibraryScreen(
    playbackState: PlaybackState,
    favorites: Set<String>,
    allSongs: List<Song>,
    localSongs: List<Song>,
    modifier: Modifier = Modifier,
    favoriteSongs: List<Song> = emptyList(),
    downloadedSongs: List<Song> = emptyList(),
    downloadStatus: Map<String, DownloadStatus> = emptyMap(),
    playlists: List<Playlist> = emptyList(),
    albums: List<Album> = emptyList(),
    artists: List<Artist> = emptyList(),
    savedAlbums: List<Album> = emptyList(),
    followedArtists: List<Artist> = emptyList(),
    pinnedPlaylistIds: List<String> = emptyList(),
    libraryLayout: LibraryLayout = LibraryLayout.LIST,
    hideExplicit: Boolean = false,
    isVisible: Boolean = true,
    onScanLocalSongs: () -> Unit,
    onSongClick: (Song) -> Unit,
    onPlayQueue: (List<Song>, Int) -> Unit = { _, _ -> },
    onFavoriteClick: (Song) -> Unit,
    onTrackMoreClick: ((Song) -> Unit)? = null,
    onCreatePlaylist: (String) -> Unit = {},
    onDeletePlaylist: (String) -> Unit = {},
    onRemoveSongFromPlaylist: (playlistId: String, songId: String) -> Unit = { _, _ -> },
    onRenamePlaylist: (playlistId: String, newName: String) -> Unit = { _, _ -> },
    onMoveSong: (playlistId: String, from: Int, to: Int) -> Unit = { _, _, _ -> },
    onUpdateDescription: (playlistId: String, description: String) -> Unit = { _, _ -> },
    onOpenAlbum: (Album) -> Unit = {},
    onOpenArtist: (Artist) -> Unit = {},
    onSharePlaylist: (Playlist) -> Unit = {},
    onToggleSavedAlbum: (Album) -> Unit = {},
    onToggleFollowedArtist: (Artist) -> Unit = {},
    onTogglePinPlaylist: (String) -> Unit = {},
    onToggleLayout: () -> Unit = {},
    onSetPlaylistCover: (playlistId: String, uri: Uri) -> Unit = { _, _ -> },
    onRemovePlaylistCover: (String) -> Unit = {},
    onDownloadPlaylist: (Playlist) -> Unit = {},
    onOpenStorageDashboard: () -> Unit = {},
    onImportPlaylistsUri: (Uri, (String) -> Unit) -> Unit = { _, _ -> },
    onImportPlaylistsText: (String, String, (String) -> Unit) -> Unit = { _, _, _ -> },
    onImportSpotifyUrl: (url: String, onStatus: (String) -> Unit, onDone: (message: String, success: Boolean) -> Unit) -> Unit = { _, _, _ -> },
    onBackupAllPlaylistsUri: (Uri, (Boolean) -> Unit) -> Unit = { _, _ -> },
    onSavePlaylistExportUri: (Uri, String, (Boolean) -> Unit) -> Unit = { _, _, _ -> },
    onSharePlaylistExportFile: (filename: String, mimeType: String, content: String) -> Unit = { _, _, _ -> },
    openPlaylistId: String? = null,
    onPlaylistDeepLinkConsumed: () -> Unit = {},
    onTogglePlayback: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf("Playlists") }
    var selectedPlaylistId by remember { mutableStateOf<String?>(null) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var showImportPlaylistDialog by remember { mutableStateOf(false) }
    var importNameInput by remember { mutableStateOf("") }
    var importTextInput by remember { mutableStateOf("") }
    var importSpotifyUrl by remember { mutableStateOf("") }
    var isImportingSpotify by remember { mutableStateOf(false) }
    var spotifyImportStatus by remember { mutableStateOf<String?>(null) }
    var newPlaylistName by remember { mutableStateOf("") }
    var importBannerMessage by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var librarySort by remember { mutableStateOf(LibrarySort.RECENT) }
    var playlistSort by remember { mutableStateOf(PlaylistListSort.RECENT) }
    var showLikedRecords by rememberSaveable { mutableStateOf(false) }
    val playlistShelfState = rememberLazyListState()

    val importFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onImportPlaylistsUri(uri) { msg -> importBannerMessage = msg }
        }
    }

    val backupAllPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            onBackupAllPlaylistsUri(uri) { ok ->
                importBannerMessage = if (ok) "Saved library playlists backup (.json)" else "Couldn't write backup"
            }
        }
    }

    // A spotifly://playlist link selects the playlist once, then releases the
    // request so backing out of the detail does not reopen it.
    LaunchedEffect(openPlaylistId) {
        val id = openPlaylistId ?: return@LaunchedEffect
        if (playlists.any { it.id == id }) {
            selectedPlaylistId = id
        }
        onPlaylistDeepLinkConsumed()
    }

    val activePlaylist = playlists.find { it.id == selectedPlaylistId }

    if (activePlaylist != null) {
        PlaylistDetailView(
            playlist = activePlaylist,
            playbackState = playbackState,
            favorites = favorites,
            hideExplicit = hideExplicit,
            onBackClick = { selectedPlaylistId = null },
            onPlayQueue = onPlayQueue,
            onFavoriteClick = onFavoriteClick,
            onRemoveSong = { songId -> onRemoveSongFromPlaylist(activePlaylist.id, songId) },
            onRenamePlaylist = { newName -> onRenamePlaylist(activePlaylist.id, newName) },
            onDeletePlaylist = {
                onDeletePlaylist(activePlaylist.id)
                selectedPlaylistId = null
            },
            onMoveSong = { from, to -> onMoveSong(activePlaylist.id, from, to) },
            onUpdateDescription = { description ->
                onUpdateDescription(activePlaylist.id, description)
            },
            onSharePlaylist = { onSharePlaylist(activePlaylist) },
            onSetCover = { uri -> onSetPlaylistCover(activePlaylist.id, uri) },
            onRemoveCover = { onRemovePlaylistCover(activePlaylist.id) },
            onDownloadAll = { onDownloadPlaylist(activePlaylist) },
            onSaveExportUri = onSavePlaylistExportUri,
            onShareExportFile = onSharePlaylistExportFile,
            onTogglePlayback = onTogglePlayback,
            modifier = modifier
        )
        return
    }

    val permissionToRequest = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, permissionToRequest) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasPermission = isGranted
        if (isGranted) {
            onScanLocalSongs()
        }
    }

    fun visibleSongs(songs: List<Song>): List<Song> = songs
        .filterNot { hideExplicit && it.isExplicit }
        .filter { LibraryGrouping.matches(it, searchQuery) }

    val visiblePlaylists = remember(playlists, searchQuery, playlistSort, pinnedPlaylistIds) {
        val filtered = playlists.filter { LibrarySorting.matchesPlaylist(it, searchQuery) }
        LibrarySorting.playlists(filtered, playlistSort)
    }

    val visibleAlbums = remember(albums, searchQuery, librarySort) {
        val filtered = albums.filter {
            searchQuery.isBlank() ||
                it.title.contains(searchQuery.trim(), ignoreCase = true) ||
                it.artist.contains(searchQuery.trim(), ignoreCase = true)
        }
        LibrarySorting.albums(filtered, librarySort)
    }

    val visibleArtists = remember(artists, searchQuery, librarySort) {
        val filtered = artists.filter {
            searchQuery.isBlank() || it.name.contains(searchQuery.trim(), ignoreCase = true)
        }
        LibrarySorting.artists(filtered, librarySort)
    }

    // Saved/followed items are looked up in the live catalogue first so new tracks
    // show up, then fall back to the stored copy when the catalogue is offline.
    val savedAlbumRows = remember(savedAlbums, visibleAlbums) {
        val byId = visibleAlbums.associateBy { it.id }
        savedAlbums.map { byId[it.id] ?: it }
            .filter { searchQuery.isBlank() || it.title.contains(searchQuery.trim(), true) }
    }
    val followedArtistRows = remember(followedArtists, visibleArtists) {
        val byId = visibleArtists.associateBy { it.id }
        followedArtists.map { byId[it.id] ?: it }
            .filter { searchQuery.isBlank() || it.name.contains(searchQuery.trim(), true) }
    }
    val savedAlbumIds = savedAlbums.map { it.id }.toSet()
    val followedArtistIds = followedArtists.map { it.id }.toSet()
    val otherAlbums = visibleAlbums.filterNot { it.id in savedAlbumIds }
    val otherArtists = visibleArtists.filterNot { it.id in followedArtistIds }

    val pinnedPlaylists = pinnedPlaylistIds.mapNotNull { id -> visiblePlaylists.find { it.id == id } }
    val unpinnedPlaylists = visiblePlaylists.filterNot { it.id in pinnedPlaylistIds }
    val likedCollection = remember(favoriteSongs, allSongs, favorites, hideExplicit) {
        val songs = favoriteSongs.ifEmpty { allSongs.filter { it.id in favorites } }
        Playlist(id = "liked-songs", name = "Liked Songs", songs = songs.filterNot { hideExplicit && it.isExplicit })
    }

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

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Your Library",
                    style = DeepDescentTokens.ScreenTitleStyle
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(DeepDescentTokens.GlassFill)
                            .border(1.dp, Color(0x667FE7F5), CircleShape)
                            .clickable(onClick = onToggleLayout),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (libraryLayout == LibraryLayout.GRID) {
                                Icons.AutoMirrored.Filled.ViewList
                            } else {
                                Icons.Default.GridView
                            },
                            contentDescription = if (libraryLayout == LibraryLayout.GRID) {
                                "Show as list"
                            } else {
                                "Show as grid"
                            },
                            tint = DeepDescentTokens.TextPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    when (selectedTab) {
                        "Device" -> Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(DeepDescentTokens.GlassFill)
                                .border(1.dp, Color(0x667FE7F5), CircleShape)
                                .clickable {
                                    if (hasPermission) onScanLocalSongs()
                                    else permissionLauncher.launch(permissionToRequest)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Scan", tint = DeepDescentTokens.TextPrimary, modifier = Modifier.size(19.dp))
                        }
                        "Playlists" -> Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(DeepDescentTokens.GlassFill)
                                .border(1.dp, Color(0x667FE7F5), CircleShape)
                                .clickable { showCreatePlaylistDialog = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "New Playlist", tint = DeepDescentTokens.TextPrimary, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Deep Descent Library Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                libraryTabs.forEach { tab ->
                    val label = if (tab == "Liked Songs") "Liked" else tab
                    DeepDescentChip(
                        text = label,
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab }
                    )
                }
            }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Frosted Glass Search in Library Field
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = "Search in Your Library",
                        color = SpotifyTextSecondary,
                        fontSize = 13.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = SpotifyTextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = DeepDescentTokens.GlassFill,
                    unfocusedContainerColor = DeepDescentTokens.GlassFill,
                    focusedBorderColor = DeepDescentTokens.AccentTeal,
                    unfocusedBorderColor = DeepDescentTokens.GlassBorderSubtle,
                    focusedTextColor = DeepDescentTokens.TextPrimary,
                    unfocusedTextColor = DeepDescentTokens.TextPrimary
                ),
                modifier = Modifier.weight(1f)
            )

            val sortLabel = if (selectedTab == "Playlists") playlistSort.label else librarySort.label
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x18FFFFFF))
                    .border(1.dp, Glassmorphism.specularBorderBrush, RoundedCornerShape(14.dp))
                    .clickable {
                        if (selectedTab == "Playlists") {
                            playlistSort = playlistSort.next()
                        } else {
                            librarySort = librarySort.next()
                        }
                    }
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Sort,
                    contentDescription = "Sort",
                    tint = SpotifyWhite,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = sortLabel,
                    color = SpotifyWhite,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (selectedTab) {
            "Playlists" -> PlaylistsTab(
                pinned = pinnedPlaylists,
                rest = unpinnedPlaylists,
                likedCollection = likedCollection.takeIf {
                    searchQuery.isBlank() || it.name.contains(searchQuery.trim(), ignoreCase = true)
                },
                shelfState = playlistShelfState,
                searchQuery = searchQuery,
                layout = libraryLayout,
                isVisible = isVisible,
                bannerMessage = importBannerMessage,
                onDismissBanner = { importBannerMessage = null },
                onOpenPlaylist = { selectedPlaylistId = it.id },
                onOpenLikedSongs = {
                    searchQuery = ""
                    selectedTab = "Liked Songs"
                },
                onToggleLayout = onToggleLayout,
                onSharePlaylist = onSharePlaylist,
                onTogglePin = { onTogglePinPlaylist(it.id) },
                onCreatePlaylist = { showCreatePlaylistDialog = true },
                onImportPlaylist = { showImportPlaylistDialog = true },
                onBackupAllPlaylists = {
                    backupAllPicker.launch("Dhwani_Playlists_Backup.json")
                }
            )

            "Liked Songs" -> {
                val likedSongs = LibrarySorting.songs(
                    likedCollection.songs.filter { LibraryGrouping.matches(it, searchQuery) },
                    librarySort
                )
                if (likedSongs.isEmpty()) {
                    EmptyLibraryState(
                        icon = {
                            Icon(Icons.Default.Favorite, null, tint = SpotifyGreen, modifier = Modifier.size(48.dp))
                        },
                        title = if (searchQuery.isBlank()) "No liked songs yet" else "Nothing matches",
                        subtitle = if (searchQuery.isBlank()) {
                            "Tap the heart icon on any track to save it here"
                        } else {
                            "Try a different word"
                        }
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 148.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item { TrackCountLabel("${likedSongs.size} favorite songs") }
                        item {
                            RecordViewSwitch(showRecords = showLikedRecords, onChange = { showLikedRecords = it })
                        }
                        if (showLikedRecords) {
                            item {
                                RecordCabinet(
                                    songs = likedSongs,
                                    currentSongId = playbackState.currentSong?.id,
                                    favorites = favorites,
                                    onPlay = { index -> onPlayQueue(likedSongs, index) },
                                    onFavorite = onFavoriteClick,
                                    onMore = onTrackMoreClick?.let { open -> { index -> open(likedSongs[index]) } },
                                    isPlaying = playbackState.isPlaying,
                                    onTogglePlayback = onTogglePlayback
                                )
                            }
                        } else {
                            itemsIndexed(likedSongs, key = { _, song -> song.id }) { index, song ->
                                TrackItem(
                                    song = song,
                                    isPlaying = playbackState.currentSong?.id == song.id,
                                    isFavorite = true,
                                    isDownloaded = downloadStatus[song.id] == DownloadStatus.DOWNLOADED || song.isDownloaded,
                                    isDownloading = downloadStatus[song.id] == DownloadStatus.DOWNLOADING,
                                    onClick = { onPlayQueue(likedSongs, index) },
                                    onFavoriteClick = { onFavoriteClick(song) },
                                    onMoreClick = { onTrackMoreClick?.invoke(song) }
                                )
                            }
                        }
                    }
                }
            }

            "Albums" -> AlbumsTab(
                saved = savedAlbumRows,
                other = otherAlbums,
                isEmpty = savedAlbumRows.isEmpty() && otherAlbums.isEmpty(),
                searchQuery = searchQuery,
                layout = libraryLayout,
                savedIds = savedAlbumIds,
                onOpenAlbum = onOpenAlbum,
                onToggleSaved = onToggleSavedAlbum
            )

            "Artists" -> ArtistsTab(
                followed = followedArtistRows,
                other = otherArtists,
                isEmpty = followedArtistRows.isEmpty() && otherArtists.isEmpty(),
                searchQuery = searchQuery,
                layout = libraryLayout,
                followedIds = followedArtistIds,
                onOpenArtist = onOpenArtist,
                onToggleFollowed = onToggleFollowedArtist
            )

            "Downloaded" -> {
                val downloads = LibrarySorting.songs(visibleSongs(downloadedSongs), librarySort)
                if (downloads.isEmpty()) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        StorageDashboardShortcutBanner(
                            subtitle = "Inspect artwork & temp cache allocations",
                            onClick = onOpenStorageDashboard
                        )
                        EmptyLibraryState(
                            icon = {
                                Icon(
                                    Icons.Default.DownloadDone,
                                    null,
                                    tint = SpotifyGreen,
                                    modifier = Modifier.size(52.dp)
                                )
                            },
                            title = if (searchQuery.isBlank()) "No downloaded tracks yet" else "Nothing matches",
                            subtitle = "Download any online song to listen completely offline without internet."
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 148.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            StorageDashboardShortcutBanner(
                                subtitle = "${downloads.size} offline tracks • Manage disk usage & caches",
                                onClick = onOpenStorageDashboard
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                        item { TrackCountLabel("${downloads.size} tracks saved for offline play") }
                        itemsIndexed(downloads, key = { _, song -> song.id }) { index, song ->
                            TrackItem(
                                song = song,
                                isPlaying = playbackState.currentSong?.id == song.id,
                                isFavorite = favorites.contains(song.id),
                                isDownloaded = true,
                                onClick = { onPlayQueue(downloads, index) },
                                onFavoriteClick = { onFavoriteClick(song) },
                                onMoreClick = { onTrackMoreClick?.invoke(song) }
                            )
                        }
                    }
                }
            }

            "Device" -> {
                if (!hasPermission) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 120.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Folder,
                                contentDescription = null,
                                tint = SpotifyGreen,
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Access Device Storage",
                                color = SpotifyWhite,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Allow Dhwani to scan and play audio files saved on your phone.",
                                color = SpotifyTextSecondary,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            Button(
                                onClick = { permissionLauncher.launch(permissionToRequest) },
                                colors = ButtonDefaults.buttonColors(containerColor = SpotifyGreen),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Text(
                                    text = "Grant Storage Permission",
                                    color = SpotifyBlack,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                } else if (localSongs.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 120.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Storage,
                                contentDescription = null,
                                tint = SpotifyTextSecondary,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No local audio files found",
                                color = SpotifyWhite,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Add MP3, M4A or FLAC files to your device storage",
                                color = SpotifyTextSecondary,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = onScanLocalSongs,
                                colors = ButtonDefaults.buttonColors(containerColor = SpotifyCard)
                            ) {
                                Text(text = "Rescan Storage", color = SpotifyWhite)
                            }
                        }
                    }
                } else {
                    val deviceSongs = LibrarySorting.songs(visibleSongs(localSongs), librarySort)
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 148.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item { TrackCountLabel("${deviceSongs.size} tracks on device") }
                        itemsIndexed(deviceSongs, key = { _, song -> song.id }) { index, song ->
                            TrackItem(
                                song = song,
                                isPlaying = playbackState.currentSong?.id == song.id,
                                isFavorite = favorites.contains(song.id),
                                onClick = { onPlayQueue(deviceSongs, index) },
                                onFavoriteClick = { onFavoriteClick(song) },
                                onMoreClick = { onTrackMoreClick?.invoke(song) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreatePlaylistDialog) {
        AlertDialog(
            onDismissRequest = { showCreatePlaylistDialog = false },
            title = { Text(text = "New Playlist", color = SpotifyWhite) },
            text = {
                OutlinedTextField(
                    value = newPlaylistName,
                    onValueChange = { newPlaylistName = it },
                    placeholder = { Text(text = "My Awesome Playlist", color = SpotifyTextSecondary) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = SpotifyWhite,
                        unfocusedTextColor = SpotifyWhite,
                        focusedBorderColor = SpotifyGreen,
                        unfocusedBorderColor = SpotifyCard,
                        focusedContainerColor = SpotifyCard,
                        unfocusedContainerColor = SpotifyCard
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val name = newPlaylistName.trim().ifEmpty { "My Playlist" }
                        onCreatePlaylist(name)
                        showCreatePlaylistDialog = false
                        newPlaylistName = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SpotifyGreen)
                ) {
                    Text(text = "Create", color = SpotifyBlack, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreatePlaylistDialog = false }) {
                    Text(text = "Cancel", color = SpotifyTextSecondary)
                }
            },
            containerColor = SpotifyElevated
        )
    }

    if (showImportPlaylistDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!isImportingSpotify) {
                    showImportPlaylistDialog = false
                    spotifyImportStatus = null
                }
            },
            containerColor = SpotifyElevated,
            title = { Text(text = "Import Playlist", color = SpotifyWhite, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Paste a public Spotify playlist link, pick a file (.csv, .m3u, .m3u8, .json), or paste track lines:",
                        color = SpotifyTextSecondary,
                        fontSize = 12.sp
                    )
                    OutlinedTextField(
                        value = importSpotifyUrl,
                        onValueChange = {
                            importSpotifyUrl = it
                            if (!isImportingSpotify) spotifyImportStatus = null
                        },
                        enabled = !isImportingSpotify,
                        label = { Text("Spotify playlist link", color = SpotifyTextSecondary, fontSize = 12.sp) },
                        placeholder = {
                            Text("https://open.spotify.com/playlist/…", color = SpotifyTextSecondary.copy(alpha = 0.6f), fontSize = 12.sp)
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = SpotifyWhite,
                            unfocusedTextColor = SpotifyWhite,
                            focusedBorderColor = SpotifyGreen,
                            unfocusedBorderColor = SpotifyCard,
                            focusedContainerColor = SpotifyCard,
                            unfocusedContainerColor = SpotifyCard
                        )
                    )
                    Button(
                        enabled = importSpotifyUrl.isNotBlank() && !isImportingSpotify,
                        onClick = {
                            val url = importSpotifyUrl.trim()
                            isImportingSpotify = true
                            spotifyImportStatus = "Starting Spotify import…"
                            onImportSpotifyUrl(
                                url,
                                { status -> spotifyImportStatus = status },
                                { message, success ->
                                    isImportingSpotify = false
                                    importBannerMessage = message
                                    if (success) {
                                        importSpotifyUrl = ""
                                        spotifyImportStatus = null
                                        showImportPlaylistDialog = false
                                    } else {
                                        spotifyImportStatus = message
                                    }
                                }
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SpotifyGreen),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (isImportingSpotify) "Importing…" else "Import from Spotify Link",
                            color = SpotifyBlack,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    spotifyImportStatus?.let { status ->
                        Text(
                            text = status,
                            color = SpotifyGreen,
                            fontSize = 12.sp
                        )
                    }
                    Button(
                        enabled = !isImportingSpotify,
                        onClick = {
                            showImportPlaylistDialog = false
                            importFilePicker.launch(arrayOf("*/*"))
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SpotifyCard),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Choose .csv / .m3u / .json File", color = SpotifyWhite, fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedTextField(
                        value = importNameInput,
                        onValueChange = { importNameInput = it },
                        enabled = !isImportingSpotify,
                        label = { Text("Playlist name (optional)", color = SpotifyTextSecondary, fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = SpotifyWhite,
                            unfocusedTextColor = SpotifyWhite,
                            focusedBorderColor = SpotifyGreen,
                            unfocusedBorderColor = SpotifyCard,
                            focusedContainerColor = SpotifyCard,
                            unfocusedContainerColor = SpotifyCard
                        )
                    )
                    OutlinedTextField(
                        value = importTextInput,
                        onValueChange = { importTextInput = it },
                        enabled = !isImportingSpotify,
                        label = { Text("Paste M3U, CSV, JSON, or 'Artist - Song' lines", color = SpotifyTextSecondary, fontSize = 12.sp) },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = SpotifyWhite,
                            unfocusedTextColor = SpotifyWhite,
                            focusedBorderColor = SpotifyGreen,
                            unfocusedBorderColor = SpotifyCard,
                            focusedContainerColor = SpotifyCard,
                            unfocusedContainerColor = SpotifyCard
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = importTextInput.isNotBlank() && !isImportingSpotify,
                    onClick = {
                        val fallback = importNameInput.trim().ifEmpty { "Imported Mix" }
                        onImportPlaylistsText(importTextInput, fallback) { msg ->
                            importBannerMessage = msg
                        }
                        importNameInput = ""
                        importTextInput = ""
                        showImportPlaylistDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SpotifyGreen)
                ) {
                    Text("Import Text", color = SpotifyBlack, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isImportingSpotify,
                    onClick = {
                        showImportPlaylistDialog = false
                        spotifyImportStatus = null
                    }
                ) {
                    Text(text = "Cancel", color = SpotifyTextSecondary)
                }
            }
        )
    }
    }
}

@Composable
private fun PlaylistsTab(
    pinned: List<Playlist>,
    rest: List<Playlist>,
    likedCollection: Playlist?,
    shelfState: LazyListState,
    searchQuery: String,
    layout: LibraryLayout,
    isVisible: Boolean = true,
    bannerMessage: String? = null,
    onDismissBanner: () -> Unit = {},
    onOpenPlaylist: (Playlist) -> Unit,
    onOpenLikedSongs: () -> Unit,
    onToggleLayout: () -> Unit,
    onSharePlaylist: (Playlist) -> Unit,
    onTogglePin: (Playlist) -> Unit,
    onCreatePlaylist: () -> Unit,
    onImportPlaylist: () -> Unit = {},
    onBackupAllPlaylists: () -> Unit = {}
) {
    if (likedCollection == null && pinned.isEmpty() && rest.isEmpty()) {
        Column(modifier = Modifier.fillMaxSize()) {
            PlaylistManagementActionsRow(
                bannerMessage = bannerMessage,
                onDismissBanner = onDismissBanner,
                onCreatePlaylist = onCreatePlaylist,
                onImportPlaylist = onImportPlaylist,
                onBackupAllPlaylists = onBackupAllPlaylists
            )
            EmptyLibraryMessage(
                text = "No playlists match \"$searchQuery\""
            )
        }
        return
    }

    if (layout == LibraryLayout.GRID) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 140.dp),
            contentPadding = PaddingValues(bottom = 148.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                PlaylistManagementActionsRow(
                    bannerMessage = bannerMessage,
                    onDismissBanner = onDismissBanner,
                    onCreatePlaylist = onCreatePlaylist,
                    onImportPlaylist = onImportPlaylist,
                    onBackupAllPlaylists = onBackupAllPlaylists
                )
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                PlaylistRackHeader("Playlist Wall", "View shelf", onToggleLayout)
            }
            if (pinned.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) { SectionLabel("Pinned") }
            }
            if (likedCollection != null) {
                item(key = "liked-songs-tile") {
                    PlaylistRecordTile(likedCollection, isLikedSongs = true, onClick = onOpenLikedSongs)
                }
            }
            if (pinned.isNotEmpty()) {
                gridItems(pinned, key = { "pinned_${it.id}" }) { playlist ->
                    PlaylistWallTile(playlist, isPinned = true, onOpenPlaylist, onTogglePin)
                }
            }
            if (pinned.isNotEmpty() && rest.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) { SectionLabel("All playlists") }
            }
            gridItems(rest, key = { "playlist_${it.id}" }) { playlist ->
                PlaylistWallTile(playlist, isPinned = false, onOpenPlaylist, onTogglePin)
            }
        }
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 148.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (searchQuery.isBlank() || likedCollection != null) {
            item {
                val coverFlowItems = remember(likedCollection, pinned, rest) {
                    buildList {
                        if (likedCollection != null) add(likedCollection to true)
                        (pinned + rest).forEach { add(it to false) }
                    }
                }
                if (coverFlowItems.isNotEmpty()) {
                    LibraryCoverFlow(
                        items = coverFlowItems,
                        isVisible = isVisible,
                        onOpenPlaylist = { playlist, isLiked ->
                            if (isLiked) onOpenLikedSongs() else onOpenPlaylist(playlist)
                        }
                    )
                }
            }
        }
        item {
            PlaylistManagementActionsRow(
                bannerMessage = bannerMessage,
                onDismissBanner = onDismissBanner,
                onCreatePlaylist = onCreatePlaylist,
                onImportPlaylist = onImportPlaylist,
                onBackupAllPlaylists = onBackupAllPlaylists
            )
        }
        if (pinned.isNotEmpty()) {
            item { SectionLabel("Pinned") }
            itemsIndexed(pinned, key = { _, it -> "pinned_${it.id}" }) { idx, playlist ->
                PlaylistRow(playlist, idx, isVisible, onOpenPlaylist, onSharePlaylist, onTogglePin, isPinned = true)
            }
        }
        if (pinned.isNotEmpty() && rest.isNotEmpty()) {
            item { SectionLabel("All playlists") }
        }
        itemsIndexed(rest, key = { _, it -> it.id }) { idx, playlist ->
            PlaylistRow(playlist, idx + pinned.size, isVisible, onOpenPlaylist, onSharePlaylist, onTogglePin, isPinned = false)
        }
        if (searchQuery.isBlank() && pinned.isEmpty() && rest.isEmpty()) {
            item { EmptyLibraryMessage("No playlists created yet") }
        }
    }
}

@Composable
private fun PlaylistRackHeader(title: String, actionLabel: String, onAction: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.weight(1f)) { SectionLabel(title) }
        TextButton(onClick = onAction) { Text(actionLabel, color = SpotifyGreen) }
    }
}

@Composable
private fun PlaylistManagementActionsRow(
    bannerMessage: String?,
    onDismissBanner: () -> Unit,
    onCreatePlaylist: () -> Unit,
    onImportPlaylist: () -> Unit,
    onBackupAllPlaylists: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        CreatePlaylistCard(onCreatePlaylist)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(DeepDescentTokens.GlassFill)
                    .border(1.dp, DeepDescentTokens.GlassBorderSubtle, RoundedCornerShape(14.dp))
                    .clickable(onClick = onImportPlaylist)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.FileUpload,
                    contentDescription = null,
                    tint = DeepDescentTokens.AccentTeal,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Import Playlist",
                    color = DeepDescentTokens.TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(DeepDescentTokens.GlassFill)
                    .border(1.dp, DeepDescentTokens.GlassBorderSubtle, RoundedCornerShape(14.dp))
                    .clickable(onClick = onBackupAllPlaylists)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.FileDownload,
                    contentDescription = null,
                    tint = DeepDescentTokens.AccentTeal,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Backup All",
                    color = DeepDescentTokens.TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
        if (!bannerMessage.isNullOrBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Glassmorphism.accentGlassBrush(SpotifyGreen, 0.18f))
                    .border(0.8.dp, Glassmorphism.accentGlassBorderBrush(SpotifyGreen), RoundedCornerShape(12.dp))
                    .clickable(onClick = onDismissBanner)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = bannerMessage,
                    color = SpotifyGreenBright,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Text(text = "OK", color = SpotifyWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun StorageDashboardShortcutBanner(
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Glassmorphism.darkGlassBrush)
            .border(1.dp, Glassmorphism.specularBorderBrush, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Storage,
            contentDescription = null,
            tint = SpotifyGreenBright,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Storage & Cache Dashboard",
                color = SpotifyWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                color = SpotifyTextSecondary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = "Manage",
            color = SpotifyGreenBright,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun CreatePlaylistCard(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(DeepDescentTokens.GlassFill)
            .border(1.dp, DeepDescentTokens.GlassBorderSubtle, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(DeepDescentTokens.ChipSelectedFill)
                .border(1.dp, DeepDescentTokens.AccentTeal.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "New",
                tint = DeepDescentTokens.AccentTeal,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column {
            Text(
                text = "Create Playlist",
                style = DeepDescentTokens.ItemTitleStyle
            )
            Text(
                text = "Build your personal music collection",
                style = DeepDescentTokens.ItemSubtitleStyle.copy(fontSize = 12.sp)
            )
        }
    }
}

@Composable
private fun LibraryCoverFlow(
    items: List<Pair<Playlist, Boolean>>,
    isVisible: Boolean,
    onOpenPlaylist: (Playlist, Boolean) -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    val motion3d = LocalMotion3DEnabled.current
    val density = LocalDensity.current.density
    val swayEnabled = !reduceMotion && motion3d
    val clockMs = rememberDeepDescentClockMs(isVisible = isVisible, enabled = swayEnabled)
    val swayT = if (swayEnabled) pingPongEased(clockMs, periodMs = 8000) else 0.5f
    val groupRotY = if (swayEnabled) -18f + 36f * swayT else 0f

    var centerIndex by remember(items.size) { mutableStateOf(0) }
    val count = items.size
    val accentTeal = DeepDescentTokens.AccentTeal

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(230.dp)
            .graphicsLayer {
                rotationY = groupRotY
                cameraDistance = 14f * density
            },
        contentAlignment = Alignment.Center
    ) {
        val slots = remember(count, centerIndex) {
            when (count) {
                1 -> listOf(0 to 0)
                2 -> listOf(0 to 0, ((centerIndex + 1) % 2) to 1)
                else -> listOf(
                    ((centerIndex - 1 + count) % count) to -1,
                    ((centerIndex + 1) % count) to 1,
                    centerIndex to 0
                )
            }
        }

        for ((itemIdx, slot) in slots) {
            val (playlist, isLiked) = items[itemIdx]
            val isCenter = slot == 0
            val offsetXDp = when (slot) {
                -1 -> -120f
                1 -> 120f
                else -> 0f
            }
            val cardRotY = when (slot) {
                -1 -> 48f
                1 -> -48f
                else -> 0f
            }
            val cardScale = if (isCenter) 1.06f else 0.86f
            val cardZ = if (isCenter) 2f else 1f
            val fallbackGrad = DeepDescentTokens.CoverGradients[(itemIdx + 4) % DeepDescentTokens.CoverGradients.size]
            val coverUrl = playlist.coverPath ?: playlist.songs.firstOrNull { !it.artworkUrl.isNullOrBlank() }?.artworkUrl

            Box(
                modifier = Modifier
                    .zIndex(cardZ)
                    .size(width = 150.dp, height = 190.dp)
                    .graphicsLayer {
                        translationX = offsetXDp * density
                        rotationY = cardRotY
                        scaleX = cardScale
                        scaleY = cardScale
                        cameraDistance = 14f * density
                    }
                    .drawBehind {
                        drawRoundRect(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    accentTeal.copy(alpha = 0.30f),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = size.maxDimension * 0.65f
                            ),
                            cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx())
                        )
                    }
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(fallbackGrad))
                    .border(1.dp, DeepDescentTokens.GlassBorderStrong, RoundedCornerShape(22.dp))
                    .clickable {
                        if (isCenter) {
                            onOpenPlaylist(playlist, isLiked)
                        } else {
                            centerIndex = itemIdx
                        }
                    }
            ) {
                if (!coverUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = coverUrl,
                        contentDescription = playlist.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0.0f to Color.Transparent,
                                    0.5f to Color(0x44000000),
                                    1.0f to Color(0xCC03061A)
                                )
                            )
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                ) {
                    Text(
                        text = playlist.name,
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = DeepDescentTokens.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isLiked) "Heart tracks" else "${playlist.songs.size} tracks",
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        color = DeepDescentTokens.TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaylistRow(
    playlist: Playlist,
    index: Int,
    isVisible: Boolean,
    onOpen: (Playlist) -> Unit,
    onShare: (Playlist) -> Unit,
    onTogglePin: (Playlist) -> Unit,
    isPinned: Boolean
) {
    val pillShape = RoundedCornerShape(DeepDescentTokens.RowPillRadius)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .deepDescentSwim(index = index, isVisible = isVisible)
            .height(56.dp)
            .clip(pillShape)
            .background(DeepDescentTokens.GlassFill)
            .border(1.dp, DeepDescentTokens.GlassBorderSubtle, pillShape)
            .clickable { onOpen(playlist) }
            .padding(start = 8.dp, end = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Brush.linearGradient(DeepDescentTokens.CoverGradients[index % DeepDescentTokens.CoverGradients.size])),
            contentAlignment = Alignment.Center
        ) {
            val coverUrl = playlist.coverPath ?: playlist.songs.firstOrNull { !it.artworkUrl.isNullOrBlank() }?.artworkUrl
            if (!coverUrl.isNullOrBlank()) {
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
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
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

        IconButton(onClick = { onTogglePin(playlist) }, modifier = Modifier.size(32.dp)) {
            Icon(
                imageVector = Icons.Default.PushPin,
                contentDescription = if (isPinned) "Unpin playlist" else "Pin playlist",
                tint = if (isPinned) DeepDescentTokens.AccentTeal else DeepDescentTokens.TextSubtext,
                modifier = Modifier.size(17.dp)
            )
        }
        IconButton(onClick = { onShare(playlist) }, modifier = Modifier.size(32.dp)) {
            Icon(
                imageVector = Icons.Default.Share,
                contentDescription = "Share playlist",
                tint = DeepDescentTokens.TextSubtext,
                modifier = Modifier.size(17.dp)
            )
        }
        Icon(
            imageVector = Icons.Default.PlayArrow,
            contentDescription = "Open playlist",
            tint = DeepDescentTokens.TextPrimary,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun PlaylistWallTile(
    playlist: Playlist,
    isPinned: Boolean,
    onOpen: (Playlist) -> Unit,
    onTogglePin: (Playlist) -> Unit
) {
    Box {
        PlaylistRecordTile(playlist, onClick = { onOpen(playlist) })
        IconButton(
            onClick = { onTogglePin(playlist) },
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            Box(
                modifier = Modifier.size(28.dp).background(SpotifyScrim.copy(alpha = 0.8f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PushPin,
                    contentDescription = if (isPinned) "Unpin playlist" else "Pin playlist",
                    tint = if (isPinned) SpotifyGreen else SpotifyWhite,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun AlbumsTab(
    saved: List<Album>,
    other: List<Album>,
    isEmpty: Boolean,
    searchQuery: String,
    layout: LibraryLayout,
    savedIds: Set<String>,
    onOpenAlbum: (Album) -> Unit,
    onToggleSaved: (Album) -> Unit
) {
    if (isEmpty) {
        EmptyLibraryState(
            icon = { Icon(Icons.Default.MusicNote, null, tint = SpotifyGreen, modifier = Modifier.size(48.dp)) },
            title = if (searchQuery.isBlank()) "No albums yet" else "Nothing matches",
            subtitle = "Save an album, or let your library grow as you play"
        )
        return
    }

    val sections = buildList {
        if (saved.isNotEmpty()) add("Saved albums" to saved)
        if (other.isNotEmpty()) add("All albums" to other)
    }

    if (layout == LibraryLayout.GRID) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(bottom = 148.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            sections.forEach { (label, items) ->
                item(span = { GridItemSpan(maxLineSpan) }) { SectionLabel(label) }
                gridItems(items, key = { "${label}_${it.id}" }) { album ->
                    LibraryEntityCard(
                        title = album.title,
                        subtitle = album.displayArtist,
                        artworkUrl = album.artworkUrl,
                        isCircle = false,
                        fallback = { Icon(Icons.Default.MusicNote, null, tint = it) },
                        onClick = { onOpenAlbum(album) },
                        overlay = {
                            SavedAlbumButton(album, album.id in savedIds, onToggleSaved)
                        }
                    )
                }
            }
        }
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 148.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        sections.forEach { (label, items) ->
            item { SectionLabel(label) }
            items(items, key = { "${label}_${it.id}" }) { album ->
                LibraryEntityRow(
                    title = album.title,
                    subtitle = buildString {
                        append(album.displayArtist)
                        if (album.year > 0) append(" • ${album.year}")
                        append(" • ${album.trackCount} tracks")
                    },
                    artworkUrl = album.artworkUrl,
                    isCircle = false,
                    fallback = { Icon(Icons.Default.MusicNote, null, tint = it) },
                    onClick = { onOpenAlbum(album) },
                    trailing = {
                        SavedAlbumButton(album, album.id in savedIds, onToggleSaved)
                    }
                )
            }
        }
    }
}

@Composable
private fun SavedAlbumButton(album: Album, isSaved: Boolean, onToggle: (Album) -> Unit) {
    IconButton(onClick = { onToggle(album) }) {
        Icon(
            imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
            contentDescription = if (isSaved) "Remove saved album" else "Save album",
            tint = if (isSaved) SpotifyGreen else SpotifyTextSecondary,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun ArtistsTab(
    followed: List<Artist>,
    other: List<Artist>,
    isEmpty: Boolean,
    searchQuery: String,
    layout: LibraryLayout,
    followedIds: Set<String>,
    onOpenArtist: (Artist) -> Unit,
    onToggleFollowed: (Artist) -> Unit
) {
    if (isEmpty) {
        EmptyLibraryState(
            icon = { Icon(Icons.Default.Person, null, tint = SpotifyGreen, modifier = Modifier.size(48.dp)) },
            title = if (searchQuery.isBlank()) "No artists yet" else "Nothing matches",
            subtitle = "Follow an artist, or let your library grow as you play"
        )
        return
    }

    val sections = buildList {
        if (followed.isNotEmpty()) add("Following" to followed)
        if (other.isNotEmpty()) add("Artists in your library" to other)
    }

    if (layout == LibraryLayout.GRID) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(bottom = 148.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            sections.forEach { (label, items) ->
                item(span = { GridItemSpan(maxLineSpan) }) { SectionLabel(label) }
                gridItems(items, key = { "${label}_${it.id}" }) { artist ->
                    LibraryEntityCard(
                        title = artist.name,
                        subtitle = "${artist.trackCount} songs",
                        artworkUrl = artist.artworkUrl,
                        isCircle = true,
                        fallback = { Icon(Icons.Default.Person, null, tint = it) },
                        onClick = { onOpenArtist(artist) },
                        overlay = { FollowedArtistButton(artist, artist.id in followedIds, onToggleFollowed) }
                    )
                }
            }
        }
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 148.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        sections.forEach { (label, items) ->
            item { SectionLabel(label) }
            items(items, key = { "${label}_${it.id}" }) { artist ->
                LibraryEntityRow(
                    title = artist.name,
                    subtitle = "${artist.trackCount} songs • ${artist.albumCount} albums",
                    artworkUrl = artist.artworkUrl,
                    isCircle = true,
                    fallback = { Icon(Icons.Default.Person, null, tint = it) },
                    onClick = { onOpenArtist(artist) },
                    trailing = {
                        FollowedArtistButton(artist, artist.id in followedIds, onToggleFollowed)
                    }
                )
            }
        }
    }
}

@Composable
private fun FollowedArtistButton(artist: Artist, isFollowed: Boolean, onToggle: (Artist) -> Unit) {
    IconButton(onClick = { onToggle(artist) }) {
        Icon(
            imageVector = if (isFollowed) Icons.Default.CheckCircle else Icons.Default.PersonAdd,
            contentDescription = if (isFollowed) "Unfollow artist" else "Follow artist",
            tint = if (isFollowed) SpotifyGreen else SpotifyTextSecondary,
            modifier = Modifier.size(20.dp)
        )
    }
}
