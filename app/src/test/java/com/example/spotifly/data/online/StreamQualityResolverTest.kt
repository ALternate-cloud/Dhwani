package com.example.spotifly.data.online

import com.example.spotifly.model.Song
import com.example.spotifly.model.StreamQuality
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StreamQualityResolverTest {

    private val saavn320Url = "https://aac.saavncdn.com/372/38de816bee7a6df4607f1f0e6822c5bc_160.mp4"

    @Test
    fun `high quality resolves to 320 when track supports 320`() {
        val resolved = StreamQualityResolver.resolveUrl(
            rawUrl = saavn320Url,
            quality = StreamQuality.HIGH,
            dataSaver = false,
            isUnmeteredNetwork = false,
            maxAvailableKbps = 320
        )
        assertEquals(
            "https://aac.saavncdn.com/372/38de816bee7a6df4607f1f0e6822c5bc_320.mp4",
            resolved
        )
    }

    @Test
    fun `high quality respects catalogue max bitrate cap`() {
        val resolved = StreamQualityResolver.resolveUrl(
            rawUrl = saavn320Url,
            quality = StreamQuality.HIGH,
            dataSaver = false,
            isUnmeteredNetwork = true,
            maxAvailableKbps = 160
        )
        assertEquals(
            "https://aac.saavncdn.com/372/38de816bee7a6df4607f1f0e6822c5bc_160.mp4",
            resolved
        )
    }

    @Test
    fun `auto quality picks 320 on unmetered and 160 on metered`() {
        val wifi = StreamQualityResolver.resolveUrl(
            rawUrl = saavn320Url,
            quality = StreamQuality.AUTO,
            dataSaver = false,
            isUnmeteredNetwork = true,
            maxAvailableKbps = 320
        )
        val cellular = StreamQualityResolver.resolveUrl(
            rawUrl = saavn320Url,
            quality = StreamQuality.AUTO,
            dataSaver = false,
            isUnmeteredNetwork = false,
            maxAvailableKbps = 320
        )
        assertEquals(
            "https://aac.saavncdn.com/372/38de816bee7a6df4607f1f0e6822c5bc_320.mp4",
            wifi
        )
        assertEquals(
            "https://aac.saavncdn.com/372/38de816bee7a6df4607f1f0e6822c5bc_160.mp4",
            cellular
        )
    }

    @Test
    fun `data saver overrides high quality down to 96 kbps`() {
        val resolved = StreamQualityResolver.resolveUrl(
            rawUrl = saavn320Url,
            quality = StreamQuality.HIGH,
            dataSaver = true,
            isUnmeteredNetwork = true,
            maxAvailableKbps = 320
        )
        assertEquals(
            "https://aac.saavncdn.com/372/38de816bee7a6df4607f1f0e6822c5bc_96.mp4",
            resolved
        )
    }

    @Test
    fun `non-saavn and preview urls are left untouched`() {
        val itunes = "https://audio-ssl.itunes.apple.com/itunes-assets/AudioPreview115/foo.m4a"
        val saavnPreview = "https://preview.saavncdn.com/123/abc_96_p.mp4"
        assertEquals(
            itunes,
            StreamQualityResolver.resolveUrl(itunes, StreamQuality.HIGH, false, true, 320)
        )
        assertEquals(
            saavnPreview,
            StreamQualityResolver.resolveUrl(saavnPreview, StreamQuality.HIGH, false, true, 320)
        )
    }

    @Test
    fun `stepDownUrl degrades 320 to 160 to 96 then null`() {
        val u320 = "https://aac.saavncdn.com/372/abc_320.mp4?token=1"
        val u160 = StreamQualityResolver.stepDownUrl(u320)
        val u96 = StreamQualityResolver.stepDownUrl(u160)
        val exhausted = StreamQualityResolver.stepDownUrl(u96)

        assertEquals("https://aac.saavncdn.com/372/abc_160.mp4?token=1", u160)
        assertEquals("https://aac.saavncdn.com/372/abc_96.mp4?token=1", u96)
        assertNull(exhausted)
    }

    @Test
    fun `resolvedBitrateKbps returns null for local and podcast tracks`() {
        val local = Song(id = "l1", title = "Local", artist = "A", isLocal = true, streamUrl = saavn320Url)
        val podcast = Song(id = "p1", title = "Ep", artist = "Host", isPodcast = true, streamUrl = saavn320Url)
        val stream = Song(id = "s1", title = "Song", artist = "A", streamUrl = saavn320Url, maxBitrateKbps = 320)

        assertNull(StreamQualityResolver.resolvedBitrateKbps(local, StreamQuality.HIGH, false, true))
        assertNull(StreamQualityResolver.resolvedBitrateKbps(podcast, StreamQuality.HIGH, false, true))
        assertEquals(320, StreamQualityResolver.resolvedBitrateKbps(stream, StreamQuality.HIGH, false, true))
    }
}
