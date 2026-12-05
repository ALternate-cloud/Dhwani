package com.example.spotifly.data.online

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.spotifly.model.Song
import com.example.spotifly.model.StreamQuality

/**
 * Resolves the streaming/download URL bitrate tier for catalogue tracks based on
 * the user's [StreamQuality] preference, Data Saver setting, network metering, and
 * the maximum bitrate reported by the catalogue.
 */
object StreamQualityResolver {

    private val SAAVN_BITRATE_SUFFIX = Regex("_(96|160|320)(\\.mp4)(\\?.*)?$")

    fun targetBitrateKbps(
        quality: StreamQuality,
        dataSaver: Boolean,
        isUnmeteredNetwork: Boolean,
        maxAvailableKbps: Int = 320
    ): Int {
        val desired = if (dataSaver) {
            StreamQuality.LOW.bitrateKbps
        } else {
            when (quality) {
                StreamQuality.LOW -> StreamQuality.LOW.bitrateKbps
                StreamQuality.NORMAL -> StreamQuality.NORMAL.bitrateKbps
                StreamQuality.HIGH -> StreamQuality.HIGH.bitrateKbps
                StreamQuality.AUTO -> if (isUnmeteredNetwork) {
                    StreamQuality.HIGH.bitrateKbps
                } else {
                    StreamQuality.NORMAL.bitrateKbps
                }
            }
        }
        val cap = maxAvailableKbps.takeIf { it > 0 } ?: StreamQuality.HIGH.bitrateKbps
        return minOf(desired, cap)
    }

    fun resolveUrl(
        rawUrl: String?,
        quality: StreamQuality,
        dataSaver: Boolean,
        isUnmeteredNetwork: Boolean,
        maxAvailableKbps: Int = 320
    ): String? {
        if (rawUrl.isNullOrBlank()) return rawUrl
        if (!SAAVN_BITRATE_SUFFIX.containsMatchIn(rawUrl)) return rawUrl
        val target = targetBitrateKbps(quality, dataSaver, isUnmeteredNetwork, maxAvailableKbps)
        return SAAVN_BITRATE_SUFFIX.replace(rawUrl) { match ->
            "_${target}${match.groupValues[2]}${match.groupValues[3]}"
        }
    }

    /** Steps a JioSaavn CDN URL down one bitrate tier (320 -> 160 -> 96) for 404 fallback. */
    fun stepDownUrl(url: String?): String? {
        if (url.isNullOrBlank()) return null
        val match = SAAVN_BITRATE_SUFFIX.find(url) ?: return null
        val current = match.groupValues[1].toIntOrNull() ?: return null
        val next = when {
            current > 160 -> 160
            current > 96 -> 96
            else -> return null
        }
        return SAAVN_BITRATE_SUFFIX.replace(url) { m ->
            "_${next}${m.groupValues[2]}${m.groupValues[3]}"
        }
    }

    fun resolvedBitrateKbps(
        song: Song,
        quality: StreamQuality,
        dataSaver: Boolean,
        isUnmeteredNetwork: Boolean
    ): Int? {
        if (song.isLocal || song.isPodcast) return null
        val resolved = resolveUrl(
            rawUrl = song.streamUrl,
            quality = quality,
            dataSaver = dataSaver,
            isUnmeteredNetwork = isUnmeteredNetwork,
            maxAvailableKbps = song.maxBitrateKbps
        ) ?: return null
        return SAAVN_BITRATE_SUFFIX.find(resolved)?.groupValues?.get(1)?.toIntOrNull()
    }

    fun isUnmeteredNetwork(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return true
        val network = cm.activeNetwork ?: return true
        val caps = cm.getNetworkCapabilities(network) ?: return true
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
    }
}
