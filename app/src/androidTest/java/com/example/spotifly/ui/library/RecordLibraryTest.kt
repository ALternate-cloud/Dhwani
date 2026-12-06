package com.example.spotifly.ui.library

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.spotifly.model.PlaybackState
import com.example.spotifly.model.Playlist
import com.example.spotifly.model.Song
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class RecordLibraryTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun playingAnExtractedRecordStartsAtItsPositionInThePlaylist() {
        val first = Song(id = "first", title = "First track")
        val second = Song(id = "second", title = "Second track")
        val songs = listOf(first, second)
        var playback: Pair<List<Song>, Int>? = null

        compose.setContent {
            PlaylistDetailView(
                playlist = Playlist(id = "test", name = "Listening room", songs = songs),
                playbackState = PlaybackState(),
                favorites = emptySet(),
                onBackClick = {},
                onPlayQueue = { queue, index -> playback = queue to index },
                onFavoriteClick = {},
                onRemoveSong = {},
                onDeletePlaylist = {}
            )
        }

        compose.onNodeWithText("Records").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Next cover").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Pull out Second track").performScrollTo().performClick()
        compose.onNodeWithText("Play record").performScrollTo().performClick()

        compose.runOnIdle { assertEquals(songs to 1, playback) }
    }

    @Test
    fun returningARecordKeepsItsCoverInFocus() {
        val songs = listOf(
            Song(id = "first", title = "First track"),
            Song(id = "second", title = "Second track")
        )
        compose.setContent {
            RecordCabinet(
                songs = songs,
                currentSongId = null,
                favorites = emptySet(),
                onPlay = {},
                onFavorite = {},
                onMore = null
            )
        }

        compose.onNodeWithContentDescription("Pull out Second track from shelf").performClick()
        compose.onNodeWithText("Return to shelf").performClick()
        compose.onNodeWithContentDescription("Pull out Second track").assertExists()
        compose.onNodeWithText("Play record").assertDoesNotExist()
    }
}
