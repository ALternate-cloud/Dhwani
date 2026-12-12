package com.example.spotifly.data.playlist

import com.example.spotifly.data.catalog.TrackMatching
import com.example.spotifly.data.online.OnlineMusicService
import com.example.spotifly.model.Playlist
import com.example.spotifly.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.UUID
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.abs

data class SpotifyImportResult(
    val playlist: Playlist? = null,
    val totalTracks: Int = 0,
    val matchedTracks: Int = 0,
    val truncatedAtEmbedLimit: Boolean = false,
    val errorMessage: String? = null
)

/**
 * Imports public Spotify playlists via the Spotify embed endpoint without requiring
 * OAuth login or a Spotify Developer API key, and resolves imported tracks to
 * playable Dhwani catalog entries.
 *
 * Also exposes pure parsers for Exportify CSV files and Spotify GDPR JSON dumps.
 */
object SpotifyPlaylistImporter {

    private const val EMBED_TRACK_LIMIT = 100
    private const val USER_AGENT =
        "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"

    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val json = Json { ignoreUnknownKeys = true }

    private val PLAYLIST_URL_REGEX = Regex(
        """https?://(?:open\.)?spotify\.com/(?:embed/)?(?:intl-[a-zA-Z-]+/)?playlist/([A-Za-z0-9]+)""",
        RegexOption.IGNORE_CASE
    )
    private val PLAYLIST_URI_REGEX = Regex(
        """spotify:playlist:([A-Za-z0-9]+)""",
        RegexOption.IGNORE_CASE
    )
    private val SHORT_LINK_REGEX = Regex(
        """https?://(?:spotify\.link|spoti\.fi)/[A-Za-z0-9_-]+""",
        RegexOption.IGNORE_CASE
    )
    private val NEXT_DATA_REGEX = Regex(
        """<script\s+id="__NEXT_DATA__"\s+type="application/json"[^>]*>(.*?)</script>""",
        setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)
    )

    fun extractPlaylistId(input: String): String? {
        val trimmed = input.trim()
        PLAYLIST_URL_REGEX.find(trimmed)?.groupValues?.getOrNull(1)?.let { return it }
        PLAYLIST_URI_REGEX.find(trimmed)?.groupValues?.getOrNull(1)?.let { return it }
        return null
    }

    fun isSpotifyPlaylistInput(input: String): Boolean {
        val trimmed = input.trim()
        if (trimmed.isBlank()) return false
        return extractPlaylistId(trimmed) != null || SHORT_LINK_REGEX.containsMatchIn(trimmed)
    }

    suspend fun fetchAndImport(
        rawInput: String,
        knownLibrary: List<Song> = emptyList(),
        onStatus: (String) -> Unit = {}
    ): SpotifyImportResult = withContext(Dispatchers.IO) {
        val trimmed = rawInput.trim()
        if (trimmed.isBlank()) {
            return@withContext SpotifyImportResult(errorMessage = "Paste a Spotify playlist link first.")
        }

        onStatus("Reading Spotify playlist link…")
        val playlistId = extractPlaylistId(trimmed) ?: run {
            val shortUrl = SHORT_LINK_REGEX.find(trimmed)?.value
                ?: return@withContext SpotifyImportResult(
                    errorMessage = "Couldn't find a valid Spotify playlist link."
                )
            resolveShortLinkToPlaylistId(shortUrl)
                ?: return@withContext SpotifyImportResult(
                    errorMessage = "Couldn't open that Spotify share link. Try copying the full open.spotify.com/playlist/… URL."
                )
        }

        onStatus("Fetching playlist from Spotify…")
        val embedHtml = fetchEmbedHtml(playlistId)
            ?: return@withContext SpotifyImportResult(
                errorMessage = "Couldn't load the playlist. Make sure it's set to Public and try again."
            )

        val parsed = parseEmbedHtml(embedHtml, knownLibrary)
            ?: return@withContext SpotifyImportResult(
                errorMessage = "No tracks found. Make sure the playlist is public (or export it as .csv via Exportify)."
            )

        val rawPlaylist = parsed.first
        val truncated = parsed.second
        val total = rawPlaylist.songs.size

        onStatus("Matching tracks in Dhwani (0/$total)…")
        val (resolvedSongs, matchedCount) = matchTracksToDhwani(
            songs = rawPlaylist.songs,
            knownLibrary = knownLibrary
        ) { done, all ->
            onStatus("Matching tracks in Dhwani ($done/$all)…")
        }

        val finalPlaylist = rawPlaylist.copy(
            songs = resolvedSongs,
            updatedAt = System.currentTimeMillis()
        )
        SpotifyImportResult(
            playlist = finalPlaylist,
            totalTracks = total,
            matchedTracks = matchedCount,
            truncatedAtEmbedLimit = truncated
        )
    }

    private fun resolveShortLinkToPlaylistId(shortUrl: String): String? {
        return runCatching {
            val request = Request.Builder()
                .url(shortUrl)
                .header("User-Agent", USER_AGENT)
                .get()
                .build()
            httpClient.newCall(request).execute().use { response ->
                val finalUrl = response.request.url.toString()
                extractPlaylistId(finalUrl)?.let { return@use it }
                val body = response.body?.string().orEmpty()
                extractPlaylistId(body)
            }
        }.getOrNull()
    }

    private fun fetchEmbedHtml(playlistId: String): String? {
        val url = "https://open.spotify.com/embed/playlist/$playlistId"
        return runCatching {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", USER_AGENT)
                .header("Accept", "text/html,application/xhtml+xml")
                .header("Accept-Language", "en-US,en;q=0.9")
                .get()
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                response.body?.string()?.takeIf { it.isNotBlank() }
            }
        }.getOrNull()
    }

    /**
     * Parses Spotify embed HTML (`__NEXT_DATA__` JSON payload) into a [Playlist]
     * and a boolean indicating whether the playlist hit the embed 100-track cap.
     */
    internal fun parseEmbedHtml(
        html: String,
        knownLibrary: List<Song> = emptyList()
    ): Pair<Playlist, Boolean>? {
        val nextDataJson = NEXT_DATA_REGEX.find(html)?.groupValues?.getOrNull(1) ?: return null
        val root = runCatching { json.parseToJsonElement(nextDataJson).jsonObject }.getOrNull() ?: return null
        val entity = root["props"]?.jsonObject
            ?.get("pageProps")?.jsonObject
            ?.get("state")?.jsonObject
            ?.get("data")?.jsonObject
            ?.get("entity")?.jsonObject
            ?: return null

        val name = entity["name"]?.jsonPrimitive?.contentOrNull?.trim()
            ?.ifBlank { null }
            ?: entity["title"]?.jsonPrimitive?.contentOrNull?.trim()?.ifBlank { null }
            ?: "Spotify Playlist"

        val coverUrl = entity["coverArt"]?.jsonObject
            ?.get("sources")?.jsonArray
            ?.firstOrNull()?.jsonObject
            ?.get("url")?.jsonPrimitive?.contentOrNull
            ?.takeIf { it.startsWith("http") }

        val trackList = entity["trackList"]?.jsonArray ?: return null
        if (trackList.isEmpty()) return null

        val songs = trackList.mapNotNull { element ->
            val obj = element as? JsonObject ?: return@mapNotNull null
            val title = obj["title"]?.jsonPrimitive?.contentOrNull
                ?.replace('\u00a0', ' ')
                ?.trim()
                ?.takeIf { it.isNotBlank() }
                ?: return@mapNotNull null
            val artist = obj["subtitle"]?.jsonPrimitive?.contentOrNull
                ?.replace('\u00a0', ' ')
                ?.trim()
                .orEmpty()
                .ifBlank { "Unknown Artist" }
            val durationMs = obj["duration"]?.jsonPrimitive?.longOrNull?.coerceAtLeast(0L) ?: 0L
            val spotifyUri = obj["uri"]?.jsonPrimitive?.contentOrNull
            val songId = spotifyUri
                ?.substringAfterLast(':')
                ?.takeIf { it.isNotBlank() }
                ?.let { "spotify_$it" }
                ?: "imported_${UUID.randomUUID().toString().take(8)}"

            matchInLibrary(title, artist, durationMs, knownLibrary) ?: Song(
                id = songId,
                internalId = songId,
                title = title,
                artist = artist,
                artists = TrackMatching.splitArtists(artist),
                durationMs = durationMs,
                durationSec = durationMs / 1000L,
                isPlayable = true
            )
        }

        if (songs.isEmpty()) return null

        val now = System.currentTimeMillis()
        val playlist = Playlist(
            id = "playlist_${UUID.randomUUID()}",
            name = name,
            description = "Imported from Spotify",
            coverPath = coverUrl,
            createdAt = now,
            updatedAt = now,
            songs = songs
        )
        return playlist to (trackList.size >= EMBED_TRACK_LIMIT)
    }

    /**
     * Parses Exportify-style Spotify CSV playlists (handles BOM, quoted commas,
     * escaped quotes, semicolon-separated artists, and CRLF/LF).
     */
    internal fun parseSpotifyCsv(
        rawCsv: String,
        fallbackName: String,
        knownLibrary: List<Song> = emptyList()
    ): Playlist? {
        val cleaned = rawCsv.removePrefix("\uFEFF")
        val rows = parseCsvRows(cleaned)
        if (rows.size < 2) return null

        val header = rows.first().map { it.trim().lowercase() }
        val titleIdx = header.indexOfFirst { it == "track name" || it == "title" || it == "song" }
        val artistIdx = header.indexOfFirst { it.contains("artist name") || it == "artist" || it == "artists" }
        if (titleIdx < 0 || artistIdx < 0) return null

        val albumIdx = header.indexOfFirst { it == "album name" || it == "album" }
        val durationIdx = header.indexOfFirst { it == "duration (ms)" || it == "track duration (ms)" || it == "duration_ms" }
        val isrcIdx = header.indexOfFirst { it == "isrc" }
        val uriIdx = header.indexOfFirst { it == "track uri" || it == "spotify uri" || it == "uri" }
        val imageIdx = header.indexOfFirst { it.contains("album image url") || it == "image url" || it == "artwork" }

        val songs = rows.drop(1).mapNotNull { row ->
            val title = row.getOrNull(titleIdx)?.trim()?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val rawArtist = row.getOrNull(artistIdx)?.trim().orEmpty()
            val artist = rawArtist
                .split(';')
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .joinToString(", ")
                .ifBlank { "Unknown Artist" }
            val album = if (albumIdx >= 0) row.getOrNull(albumIdx)?.trim().orEmpty() else ""
            val durationMs = if (durationIdx >= 0) {
                row.getOrNull(durationIdx)?.trim()?.toLongOrNull()?.coerceAtLeast(0L) ?: 0L
            } else 0L
            val isrc = if (isrcIdx >= 0) row.getOrNull(isrcIdx)?.trim()?.takeIf { it.isNotBlank() } else null
            val uri = if (uriIdx >= 0) row.getOrNull(uriIdx)?.trim().orEmpty() else ""
            val artwork = if (imageIdx >= 0) {
                row.getOrNull(imageIdx)?.trim()?.takeIf { it.startsWith("http") }
            } else null

            val songId = uri
                .substringAfterLast(':')
                .takeIf { it.isNotBlank() && uri.contains(':') }
                ?.let { "spotify_$it" }
                ?: "imported_${UUID.randomUUID().toString().take(8)}"

            matchInLibrary(title, artist, durationMs, knownLibrary) ?: Song(
                id = songId,
                internalId = songId,
                title = title,
                artist = artist,
                artists = TrackMatching.splitArtists(artist),
                album = album,
                durationMs = durationMs,
                durationSec = durationMs / 1000L,
                artworkUrl = artwork,
                isrc = isrc,
                isPlayable = true
            )
        }

        if (songs.isEmpty()) return null
        val now = System.currentTimeMillis()
        return Playlist(
            id = "playlist_${UUID.randomUUID()}",
            name = fallbackName.trim().ifBlank { "Spotify Import" },
            description = "Imported from Spotify CSV",
            createdAt = now,
            updatedAt = now,
            songs = songs
        )
    }

    /**
     * Parses Spotify GDPR Account Data JSON (`Playlist1.json`), which looks like:
     * `{ "playlists": [ { "name": "...", "items": [ { "track": { "trackName", "artistName", "albumName" } } ] } ] }`
     */
    internal fun parseSpotifyAccountJson(
        root: JsonObject,
        knownLibrary: List<Song> = emptyList()
    ): List<Playlist>? {
        val playlistsArray = root["playlists"] as? JsonArray ?: return null
        val lookLikeSpotifyDump = playlistsArray.any { item ->
            val obj = item as? JsonObject ?: return@any false
            obj.containsKey("items") && !obj.containsKey("songs")
        }
        if (!lookLikeSpotifyDump) return null

        val now = System.currentTimeMillis()
        return playlistsArray.mapNotNull { entry ->
            val obj = entry as? JsonObject ?: return@mapNotNull null
            val name = obj["name"]?.jsonPrimitive?.contentOrNull?.trim()?.takeIf { it.isNotBlank() }
                ?: return@mapNotNull null
            val items = obj["items"] as? JsonArray ?: return@mapNotNull null
            val songs = items.mapNotNull { rawItem ->
                val trackObj = (rawItem as? JsonObject)?.get("track") as? JsonObject ?: return@mapNotNull null
                val title = trackObj["trackName"]?.jsonPrimitive?.contentOrNull?.trim()?.takeIf { it.isNotBlank() }
                    ?: return@mapNotNull null
                val artist = trackObj["artistName"]?.jsonPrimitive?.contentOrNull?.trim()
                    .orEmpty()
                    .ifBlank { "Unknown Artist" }
                val album = trackObj["albumName"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
                val uri = trackObj["trackUri"]?.jsonPrimitive?.contentOrNull.orEmpty()
                val songId = uri
                    .substringAfterLast(':')
                    .takeIf { it.isNotBlank() && uri.contains(':') }
                    ?.let { "spotify_$it" }
                    ?: "imported_${UUID.randomUUID().toString().take(8)}"

                matchInLibrary(title, artist, 0L, knownLibrary) ?: Song(
                    id = songId,
                    internalId = songId,
                    title = title,
                    artist = artist,
                    artists = TrackMatching.splitArtists(artist),
                    album = album,
                    isPlayable = true
                )
            }
            if (songs.isEmpty()) return@mapNotNull null
            Playlist(
                id = "playlist_${UUID.randomUUID()}",
                name = name,
                description = "Imported from Spotify",
                createdAt = now,
                updatedAt = now,
                songs = songs
            )
        }
    }

    internal fun looksLikeSpotifyCsvHeader(rawText: String): Boolean {
        val firstLine = rawText.removePrefix("\uFEFF")
            .lineSequence()
            .firstOrNull { it.isNotBlank() }
            ?.lowercase()
            ?: return false
        return firstLine.contains(',') &&
            (firstLine.contains("track name") || firstLine.contains("\"track name\"")) &&
            (firstLine.contains("artist name") || firstLine.contains("\"artist name\""))
    }

    /**
     * Resolves a list of imported tracks against Dhwani's known library and online
     * catalog with bounded concurrency. Returns `(resolvedSongs, matchedCount)`.
     */
    suspend fun matchTracksToDhwani(
        songs: List<Song>,
        knownLibrary: List<Song>,
        onProgress: (done: Int, total: Int) -> Unit = { _, _ -> }
    ): Pair<List<Song>, Int> = coroutineScope {
        val semaphore = Semaphore(4)
        val completed = AtomicInteger(0)
        val matched = AtomicInteger(0)
        val total = songs.size

        val resolved = songs.map { song ->
            async(Dispatchers.IO) {
                val result = if (isAlreadyResolved(song)) {
                    matched.incrementAndGet()
                    song
                } else {
                    matchInLibrary(song.title, song.artist, song.durationMs, knownLibrary)?.also {
                        matched.incrementAndGet()
                    } ?: semaphore.withPermit {
                        val query = buildSearchQuery(song)
                        val candidates = runCatching { OnlineMusicService.searchSongs(query) }.getOrDefault(emptyList())
                        val best = selectBestCandidate(song, candidates)
                        if (best != null) {
                            matched.incrementAndGet()
                            best.ensureMigrated()
                        } else {
                            song.copy(isPlayable = true)
                        }
                    }
                }
                val done = completed.incrementAndGet()
                onProgress(done, total)
                result
            }
        }.awaitAll()

        resolved to matched.get()
    }

    private fun isAlreadyResolved(song: Song): Boolean {
        return song.isLocal ||
            !song.streamUrl.isNullOrBlank() ||
            song.id.startsWith("saavn_") ||
            song.id.startsWith("yt_")
    }

    private fun buildSearchQuery(song: Song): String {
        val cleanArtist = if (song.artist.equals("Unknown Artist", ignoreCase = true)) {
            ""
        } else {
            TrackMatching.primaryArtist(song.artist)
        }
        return listOf(song.title.trim(), cleanArtist.trim())
            .filter { it.isNotBlank() }
            .joinToString(" ")
    }

    private fun matchInLibrary(
        title: String,
        artist: String,
        durationMs: Long,
        knownLibrary: List<Song>
    ): Song? {
        if (knownLibrary.isEmpty()) return null
        val requested = Song(id = "req", title = title, artist = artist, durationMs = durationMs)
        return selectBestCandidate(requested, knownLibrary)?.ensureMigrated()
    }

    internal fun selectBestCandidate(requested: Song, candidates: List<Song>): Song? {
        if (candidates.isEmpty()) return null
        val reqTitle = TrackMatching.normalizeTitle(requested.title)
        val reqArtist = TrackMatching.normalizeArtist(requested.artist)
        if (reqTitle.isBlank()) return null

        var bestSong: Song? = null
        var bestScore = Int.MIN_VALUE

        for (candidate in candidates) {
            if (!TrackMatching.isVersionCompatible(requested, candidate.title, candidate.artist)) continue
            val candTitle = TrackMatching.normalizeTitle(candidate.title)
            val candArtist = TrackMatching.normalizeArtist(candidate.artist)
            if (candTitle.isBlank()) continue

            var score = when {
                candTitle == reqTitle -> 100
                candTitle.startsWith(reqTitle) || reqTitle.startsWith(candTitle) -> 65
                candTitle.contains(reqTitle) || reqTitle.contains(candTitle) -> 45
                else -> continue
            }

            if (reqArtist.isNotBlank() && candArtist.isNotBlank()) {
                score += when {
                    candArtist == reqArtist -> 60
                    candArtist.contains(reqArtist) || reqArtist.contains(candArtist) -> 45
                    else -> -35
                }
            }

            if (requested.durationMs > 0L && candidate.durationMs > 0L) {
                val diffMs = abs(requested.durationMs - candidate.durationMs)
                score += when {
                    diffMs <= 3_000L -> 25
                    diffMs <= 8_000L -> 10
                    diffMs <= 20_000L -> -10
                    else -> -40
                }
            }

            if (candidate.id.startsWith("saavn_")) score += 8
            if (!candidate.streamUrl.isNullOrBlank()) score += 5

            if (score > bestScore) {
                bestScore = score
                bestSong = candidate
            }
        }

        return if (bestScore >= 80) bestSong else null
    }

    /**
     * RFC-4180 compliant CSV parser supporting quoted fields, escaped quotes (`""`),
     * and embedded newlines/commas.
     */
    internal fun parseCsvRows(text: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val currentRow = mutableListOf<String>()
        val currentField = StringBuilder()
        var inQuotes = false
        var i = 0

        while (i < text.length) {
            val ch = text[i]
            when {
                inQuotes -> {
                    if (ch == '"') {
                        if (i + 1 < text.length && text[i + 1] == '"') {
                            currentField.append('"')
                            i++
                        } else {
                            inQuotes = false
                        }
                    } else {
                        currentField.append(ch)
                    }
                }
                ch == '"' -> inQuotes = true
                ch == ',' -> {
                    currentRow.add(currentField.toString())
                    currentField.setLength(0)
                }
                ch == '\r' -> {
                    if (i + 1 < text.length && text[i + 1] == '\n') i++
                    currentRow.add(currentField.toString())
                    currentField.setLength(0)
                    if (currentRow.any { it.isNotBlank() }) rows.add(currentRow.toList())
                    currentRow.clear()
                }
                ch == '\n' -> {
                    currentRow.add(currentField.toString())
                    currentField.setLength(0)
                    if (currentRow.any { it.isNotBlank() }) rows.add(currentRow.toList())
                    currentRow.clear()
                }
                else -> currentField.append(ch)
            }
            i++
        }

        if (currentField.isNotEmpty() || currentRow.isNotEmpty()) {
            currentRow.add(currentField.toString())
            if (currentRow.any { it.isNotBlank() }) rows.add(currentRow.toList())
        }

        return rows
    }
}
