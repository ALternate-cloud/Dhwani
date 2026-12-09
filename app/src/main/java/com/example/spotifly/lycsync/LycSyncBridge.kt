package com.example.spotifly.lycsync

import com.example.spotifly.model.PlaybackState

/**
 * Lightweight in-process bridge feeding Dhwani's live playback and synced lyrics
 * directly into DhwaniOverlayService and DhwaniLockActivity without requiring
 * NotificationListenerService.
 */
object LycSyncBridge {
    @Volatile var title: String = ""
    @Volatile var artist: String = ""
    @Volatile var isPlaying: Boolean = false
    @Volatile var activeLyric: String = ""
    @Volatile var glowColor: Int = 0xFF5CF2D6.toInt()

    fun updateFromPlayback(state: PlaybackState, lyricOffsetMs: Long) {
        val song = state.currentSong
        title = song?.title.orEmpty()
        artist = song?.artist.orEmpty()
        isPlaying = state.isPlaying
        val lyrics = state.lyrics
        activeLyric = if (lyrics != null && lyrics.isSynced && lyrics.lines.isNotEmpty()) {
            val idx = lyrics.getActiveLineIndex((state.currentPositionMs + lyricOffsetMs).coerceAtLeast(0L))
            if (idx in lyrics.lines.indices) lyrics.lines[idx].text else ""
        } else {
            ""
        }
    }
}
