package com.example.spotifly.data.playlist

import com.example.spotifly.model.Song
import com.example.spotifly.model.SourceIds
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SpotifyPlaylistImporterTest {

    @Test
    fun extractPlaylistId_supportsStandardLocaleEmbedAndUriFormats() {
        assertEquals(
            "37i9dQZF1DXcBWIGoYBM5M",
            SpotifyPlaylistImporter.extractPlaylistId(
                "https://open.spotify.com/playlist/37i9dQZF1DXcBWIGoYBM5M?si=abc123"
            )
        )
        assertEquals(
            "37i9dQZF1DXcBWIGoYBM5M",
            SpotifyPlaylistImporter.extractPlaylistId(
                "https://open.spotify.com/intl-hi/playlist/37i9dQZF1DXcBWIGoYBM5M"
            )
        )
        assertEquals(
            "37i9dQZF1DXcBWIGoYBM5M",
            SpotifyPlaylistImporter.extractPlaylistId(
                "https://open.spotify.com/embed/playlist/37i9dQZF1DXcBWIGoYBM5M"
            )
        )
        assertEquals(
            "37i9dQZF1DXcBWIGoYBM5M",
            SpotifyPlaylistImporter.extractPlaylistId("spotify:playlist:37i9dQZF1DXcBWIGoYBM5M")
        )
        assertNull(SpotifyPlaylistImporter.extractPlaylistId("https://example.com/playlist/123"))
        assertNull(SpotifyPlaylistImporter.extractPlaylistId("just some random text"))
    }

    @Test
    fun isSpotifyPlaylistInput_detectsShortLinksToo() {
        assertTrue(SpotifyPlaylistImporter.isSpotifyPlaylistInput("https://spotify.link/abcXYZ123"))
        assertTrue(SpotifyPlaylistImporter.isSpotifyPlaylistInput("https://spoti.fi/3abc123"))
        assertTrue(SpotifyPlaylistImporter.isSpotifyPlaylistInput("spotify:playlist:12345abc"))
        assertFalse(SpotifyPlaylistImporter.isSpotifyPlaylistInput("The Weeknd - Blinding Lights"))
    }

    @Test
    fun parseEmbedHtml_extractsPlaylistMetadataAndMatchesKnownLibrary() {
        val known = Song(
            id = "saavn_blinding",
            title = "Blinding Lights",
            artist = "The Weeknd",
            durationMs = 200_040L,
            sourceIds = SourceIds(saavn = "blinding")
        )
        val html = """
            <html><body>
            <script id="__NEXT_DATA__" type="application/json">
            {
              "props": {
                "pageProps": {
                  "state": {
                    "data": {
                      "entity": {
                        "name": "Night Drive",
                        "coverArt": { "sources": [{ "url": "https://i.scdn.co/image/cover123" }] },
                        "trackList": [
                          {
                            "uri": "spotify:track:0VjIjW4GlUZAMYd2vXMi3b",
                            "title": "Blinding Lights",
                            "subtitle": "The\u00a0Weeknd",
                            "duration": 200040
                          },
                          {
                            "uri": "spotify:track:xyz987",
                            "title": "Unknown Gem",
                            "subtitle": "Indie Artist",
                            "duration": 185000
                          }
                        ]
                      }
                    }
                  }
                }
              }
            }
            </script>
            </body></html>
        """.trimIndent()

        val result = SpotifyPlaylistImporter.parseEmbedHtml(html, knownLibrary = listOf(known))
        assertNotNull(result)
        val (playlist, truncated) = result!!
        assertFalse(truncated)
        assertEquals("Night Drive", playlist.name)
        assertEquals("https://i.scdn.co/image/cover123", playlist.coverPath)
        assertEquals(2, playlist.songs.size)
        assertEquals("saavn_blinding", playlist.songs[0].id)
        assertEquals("spotify_xyz987", playlist.songs[1].id)
        assertEquals("Indie Artist", playlist.songs[1].artist)
        assertEquals(185_000L, playlist.songs[1].durationMs)
        assertTrue(playlist.songs[1].isPlayable)
    }

    @Test
    fun parseExportifyCsv_viaBackupManager_handlesQuotesCommasAndSemicolons() {
        val csv = "\uFEFF" + """
            Track URI,Track Name,Album Name,Artist Name(s),Duration (ms),ISRC
            spotify:track:111,"Hello, World","Album ""Deluxe""",Artist One; Artist Two,215000,USRC12345678
            spotify:track:222,Starboy,Starboy,The Weeknd; Daft Punk,230000,USUG11600976
        """.trimIndent()

        val playlists = PlaylistBackupManager.parseImportPayload(csv, fallbackName = "Exportify Mix")
        assertEquals(1, playlists.size)
        val playlist = playlists.single()
        assertEquals("Exportify Mix", playlist.name)
        assertEquals(2, playlist.songs.size)
        assertEquals("Hello, World", playlist.songs[0].title)
        assertEquals("Album \"Deluxe\"", playlist.songs[0].album)
        assertEquals("Artist One, Artist Two", playlist.songs[0].artist)
        assertEquals(215_000L, playlist.songs[0].durationMs)
        assertEquals("USRC12345678", playlist.songs[0].isrc)
        assertEquals("spotify_111", playlist.songs[0].id)
        assertTrue(playlist.songs[0].isPlayable)
    }

    @Test
    fun parseSpotifyAccountDataJson_viaBackupManager_importsPlaylists() {
        val rawJson = """
            {
              "playlists": [
                {
                  "name": "Gym Pump",
                  "lastModifiedDate": "2026-01-15",
                  "items": [
                    {
                      "track": {
                        "trackName": "Till I Collapse",
                        "artistName": "Eminem",
                        "albumName": "The Eminem Show",
                        "trackUri": "spotify:track:4xkOaSrkexMciUUogZKVTS"
                      }
                    },
                    {
                      "episode": {
                        "episodeName": "Ignored Episode"
                      }
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        val playlists = PlaylistBackupManager.parseImportPayload(rawJson)
        assertEquals(1, playlists.size)
        val playlist = playlists.single()
        assertEquals("Gym Pump", playlist.name)
        assertEquals(1, playlist.songs.size)
        assertEquals("Till I Collapse", playlist.songs[0].title)
        assertEquals("Eminem", playlist.songs[0].artist)
        assertEquals("The Eminem Show", playlist.songs[0].album)
        assertTrue(playlist.songs[0].isPlayable)
    }

    @Test
    fun selectBestCandidate_prefersExactVersionAndRejectsKaraoke() {
        val requested = Song(
            id = "spotify_1",
            title = "Espresso",
            artist = "Sabrina Carpenter",
            durationMs = 175_000L
        )
        val karaoke = Song(
            id = "saavn_karaoke",
            title = "Espresso (Karaoke Version)",
            artist = "Sabrina Carpenter",
            durationMs = 175_000L
        )
        val exact = Song(
            id = "saavn_espresso",
            title = "Espresso",
            artist = "Sabrina Carpenter",
            durationMs = 175_500L,
            streamUrl = "https://example.com/espresso.mp4"
        )
        val match = SpotifyPlaylistImporter.selectBestCandidate(requested, listOf(karaoke, exact))
        assertEquals("saavn_espresso", match?.id)
    }
}
