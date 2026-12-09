package com.example.spotifly.ui.components

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spotifly.data.autoplay.AutoplayCandidate
import com.example.spotifly.data.autoplay.CandidateSource
import com.example.spotifly.data.autoplay.VibeFeatures
import com.example.spotifly.data.autoplay.VibeRanker
import com.example.spotifly.model.PlaybackState
import com.example.spotifly.model.Song
import com.example.spotifly.player.MaxDevAudioEngine
import com.example.spotifly.theme.DeepDescentTokens
import com.example.spotifly.theme.InterFontFamily
import com.example.spotifly.theme.SpaceGroteskFontFamily
import com.example.spotifly.BuildConfig
import java.security.MessageDigest
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private fun verifyMaxDevPassword(input: String): Boolean {
    val expected = BuildConfig.MAX_DEV_PASS_HASH
    if (expected.isEmpty()) return false
    val digest = MessageDigest.getInstance("SHA-256")
        .digest("dhwani-maxdev-v1:${input.trim()}".toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it) }
    return digest == expected
}

@Composable
fun MaxDevPasswordDialog(
    onUnlocked: () -> Unit,
    onDismiss: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF081430),
        titleContentColor = DeepDescentTokens.TextPrimary,
        textContentColor = DeepDescentTokens.TextSubtext,
        title = {
            Text(
                text = "Max-Dev Mode",
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Enter password to unlock experimental audio, 8D orbit, beat-reactive UI, VibeRanker inspector, and telemetry.",
                    fontFamily = InterFontFamily,
                    fontSize = 13.sp,
                    color = DeepDescentTokens.TextSubtext
                )
                OutlinedTextField(
                    value = input,
                    onValueChange = {
                        input = it
                        isError = false
                    },
                    label = { Text("Password") },
                    isError = isError,
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DeepDescentTokens.AccentTeal,
                        unfocusedBorderColor = DeepDescentTokens.GlassBorder,
                        focusedTextColor = DeepDescentTokens.TextPrimary,
                        unfocusedTextColor = DeepDescentTokens.TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                if (isError) {
                    Text(
                        text = "Incorrect password",
                        color = Color(0xFFFF6B81),
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (verifyMaxDevPassword(input)) {
                        onUnlocked()
                    } else {
                        isError = true
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = DeepDescentTokens.AccentTeal)
            ) {
                Text("Unlock", color = DeepDescentTokens.PlayIconDark, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = DeepDescentTokens.TextSubtext)
            }
        }
    )
}

@Composable
fun MaxDevLabScreen(
    playbackState: PlaybackState,
    allSongs: List<Song>,
    recentlyPlayed: List<Song>,
    pitchSemitones: Float,
    reverbEnabled: Boolean,
    spatial8DEnabled: Boolean,
    audioReactiveEnabled: Boolean,
    lyricOffsetMs: Long,
    ambientMode: String,
    ambientVolume: Float,
    secretPalette: String,
    telemetryHudEnabled: Boolean,
    lycOverlayEnabled: Boolean = false,
    lycHomeOnly: Boolean = true,
    lycSceneStyle: String = "rain",
    lycShowSpectrum: Boolean = true,
    lycShowLyrics: Boolean = true,
    lycHeightFraction: Float = 0.54f,
    lycLockMode: String = "notification",
    onSpeedSelected: (Float) -> Unit,
    onPitchChanged: (Float) -> Unit,
    onReverbChanged: (Boolean) -> Unit,
    onSpatial8DChanged: (Boolean) -> Unit,
    onAudioReactiveChanged: (Boolean) -> Unit,
    onLyricOffsetChanged: (Long) -> Unit,
    onAmbientModeChanged: (String) -> Unit,
    onAmbientVolumeChanged: (Float) -> Unit,
    onSecretPaletteChanged: (String) -> Unit,
    onTelemetryHudChanged: (Boolean) -> Unit,
    onLycOverlayChanged: (Boolean) -> Unit = {},
    onLycHomeOnlyChanged: (Boolean) -> Unit = {},
    onLycSceneStyleChanged: (String) -> Unit = {},
    onLycShowSpectrumChanged: (Boolean) -> Unit = {},
    onLycShowLyricsChanged: (Boolean) -> Unit = {},
    onLycHeightFractionChanged: (Float) -> Unit = {},
    onLycLockModeChanged: (String) -> Unit = {},
    onPlayNextSong: (Song) -> Unit,
    onLockMaxDev: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val engine = remember { MaxDevAudioEngine.getInstance() }
    val spectrumBands by engine.spectrumBands.collectAsState()
    val bassEnergy by engine.bassEnergy.collectAsState()
    val orbitAngleDeg by engine.orbitAngleDeg.collectAsState()
    val visualizerStatus by engine.visualizerStatus.collectAsState()
    val audioSessionId by engine.audioSessionId.collectAsState()
    val accentTeal = DeepDescentTokens.AccentTeal

    var vibeSeed by remember { mutableIntStateOf(0) }
    val currentSong = playbackState.currentSong
    val currentProfile = remember(currentSong?.id) {
        currentSong?.let { VibeFeatures.profileFor(it) }
    }
    val nextVibePick = remember(currentSong?.id, allSongs.size, recentlyPlayed.size, vibeSeed) {
        if (currentSong == null || allSongs.isEmpty()) null
        else {
            val pool = if (vibeSeed == 0) allSongs else allSongs.shuffled()
            VibeRanker.pick(
                currentSong = currentSong,
                history = recentlyPlayed,
                candidates = pool.mapIndexed { idx, s -> AutoplayCandidate(s, CandidateSource.LIBRARY, idx) }
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepDescentTokens.DepthGradientBrush)
    ) {
        DeepDescentRays(height = 420.dp, alpha = 0.08f)
        DeepDescentBubbles()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .padding(bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(DeepDescentTokens.GlassFill)
                            .border(1.dp, DeepDescentTokens.GlassBorderStrong, CircleShape)
                            .clickable(onClick = onBack),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = DeepDescentTokens.TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text("Max-Dev Lab", style = DeepDescentTokens.ScreenTitleStyle.copy(fontSize = 22.sp))
                        Text("Experimental Audio & Telemetry", style = DeepDescentTokens.DepthLabelStyle)
                    }
                }
                IconButton(onClick = onLockMaxDev) {
                    Icon(Icons.Default.Lock, contentDescription = "Lock Max-Dev", tint = DeepDescentTokens.AccentViolet)
                }
            }

            // 1. Slowed + Reverb / Nightcore Lab
            MaxDevSectionCard(title = "Slowed + Reverb / Nightcore Lab") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DeepDescentChip(
                        text = "Normal",
                        selected = kotlin.math.abs(playbackState.playbackSpeed - 1f) < 0.03f && kotlin.math.abs(pitchSemitones) < 0.2f,
                        onClick = { onSpeedSelected(1.0f); onPitchChanged(0f); onReverbChanged(false) },
                        horizontalPadding = 10.dp, verticalPadding = 6.dp, fontSizeSp = 11f
                    )
                    DeepDescentChip(
                        text = "Slowed+Rev",
                        selected = playbackState.playbackSpeed < 0.9f && pitchSemitones <= -1.5f,
                        onClick = { onSpeedSelected(0.84f); onPitchChanged(-2f); onReverbChanged(true) },
                        horizontalPadding = 10.dp, verticalPadding = 6.dp, fontSizeSp = 11f
                    )
                    DeepDescentChip(
                        text = "Nightcore",
                        selected = playbackState.playbackSpeed > 1.15f && pitchSemitones >= 2f,
                        onClick = { onSpeedSelected(1.22f); onPitchChanged(3f); onReverbChanged(false) },
                        horizontalPadding = 10.dp, verticalPadding = 6.dp, fontSizeSp = 11f
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text("Speed: ${String.format(Locale.US, "%.2fx", playbackState.playbackSpeed)}", style = DeepDescentTokens.ItemSubtitleStyle)
                Slider(
                    value = playbackState.playbackSpeed.coerceIn(0.5f, 2.0f),
                    onValueChange = { onSpeedSelected(it) },
                    valueRange = 0.5f..2.0f,
                    colors = SliderDefaults.colors(thumbColor = accentTeal, activeTrackColor = accentTeal)
                )
                Text("Pitch: ${String.format(Locale.US, "%+.1f", pitchSemitones)} semitones", style = DeepDescentTokens.ItemSubtitleStyle)
                Slider(
                    value = pitchSemitones.coerceIn(-12f, 12f),
                    onValueChange = { onPitchChanged(it) },
                    valueRange = -12f..12f,
                    colors = SliderDefaults.colors(thumbColor = DeepDescentTokens.AccentViolet, activeTrackColor = DeepDescentTokens.AccentViolet)
                )
                MaxDevToggleRow("Hall Reverb", "PresetReverb on audio session", reverbEnabled, onReverbChanged)
            }

            // 2. 8D Spatial Orbit Audio
            MaxDevSectionCard(title = "8D Spatial Orbit Audio") {
                MaxDevToggleRow("8D Orbit Mode", "Plate spatialization + rotating soundstage", spatial8DEnabled, onSpatial8DChanged)
                if (spatial8DEnabled) {
                    Canvas(modifier = Modifier.fillMaxWidth().height(90.dp)) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val r = 34.dp.toPx()
                        drawCircle(color = accentTeal.copy(alpha = 0.35f), radius = r, center = Offset(cx, cy), style = Stroke(1.5.dp.toPx()))
                        drawCircle(color = DeepDescentTokens.TextSubtext.copy(alpha = 0.5f), radius = 6.dp.toPx(), center = Offset(cx, cy))
                        val rad = orbitAngleDeg * PI / 180.0
                        val sx = cx + (r * cos(rad)).toFloat()
                        val sy = cy + (r * sin(rad)).toFloat()
                        drawCircle(color = DeepDescentTokens.AccentViolet, radius = 8.dp.toPx(), center = Offset(sx, sy))
                    }
                }
            }

            // 3. Audio-Reactive Deep Descent + 28-Band FFT Spectrum
            MaxDevSectionCard(title = "Audio-Reactive Deep Descent") {
                MaxDevToggleRow("Beat-Reactive UI", visualizerStatus, audioReactiveEnabled, onAudioReactiveChanged)
                Spacer(Modifier.height(6.dp))
                Canvas(modifier = Modifier.fillMaxWidth().height(64.dp)) {
                    val count = spectrumBands.size.coerceAtLeast(1)
                    val gap = 3.dp.toPx()
                    val barW = ((size.width - gap * (count - 1)) / count).coerceAtLeast(2f)
                    spectrumBands.forEachIndexed { idx, amp ->
                        val h = (4.dp.toPx() + amp * (size.height - 6.dp.toPx())).coerceAtMost(size.height)
                        drawRoundRect(
                            color = if (idx < 5) DeepDescentTokens.AccentViolet else accentTeal,
                            topLeft = Offset(idx * (barW + gap), size.height - h),
                            size = Size(barW, h),
                            cornerRadius = CornerRadius(3f, 3f)
                        )
                    }
                }
            }

            // 4. VibeRanker Brain Inspector
            MaxDevSectionCard(title = "VibeRanker Brain Inspector") {
                if (currentSong != null && currentProfile != null) {
                    Text(
                        text = "Seed: ${currentSong.title} (${currentProfile.language}, ${currentProfile.genre})",
                        style = DeepDescentTokens.ItemTitleStyle.copy(fontSize = 13.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Valence: ${String.format(Locale.US, "%.2f", currentProfile.vector.valence)} · Energy: ${String.format(Locale.US, "%.2f", currentProfile.vector.energy)} · Tempo: ${String.format(Locale.US, "%.2f", currentProfile.vector.tempo)}",
                        style = DeepDescentTokens.ItemSubtitleStyle.copy(fontSize = 12.sp)
                    )
                    Spacer(Modifier.height(6.dp))
                    if (nextVibePick != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Top Match: ${nextVibePick.song.title}",
                                    style = DeepDescentTokens.ItemTitleStyle.copy(fontSize = 13.sp, color = accentTeal),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${nextVibePick.reason.name} · Score ${String.format(Locale.US, "%.2f", nextVibePick.score)} · Sim ${String.format(Locale.US, "%.2f", nextVibePick.similarity)}",
                                    style = DeepDescentTokens.ItemSubtitleStyle.copy(fontSize = 11.sp)
                                )
                            }
                            IconButton(onClick = { vibeSeed++ }) {
                                Icon(Icons.Default.Refresh, contentDescription = "Reroll", tint = accentTeal)
                            }
                            IconButton(onClick = { onPlayNextSong(nextVibePick.song) }) {
                                Icon(Icons.Default.PlayArrow, contentDescription = "Queue Next", tint = DeepDescentTokens.AccentViolet)
                            }
                        }
                    }
                } else {
                    Text("Play a track to inspect VibeRanker weights", style = DeepDescentTokens.ItemSubtitleStyle)
                }
            }

            // 5. Lyric Sync Offset Calibrator
            MaxDevSectionCard(title = "Lyric Sync Offset Calibrator") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Offset: ${if (lyricOffsetMs >= 0) "+" else ""}${lyricOffsetMs} ms", style = DeepDescentTokens.ItemSubtitleStyle)
                    TextButton(onClick = {
                        val lyrics = playbackState.lyrics
                        if (lyrics != null && currentSong != null) {
                            val lrc = buildString {
                                appendLine("[ti:${currentSong.title}]")
                                appendLine("[ar:${currentSong.artist}]")
                                lyrics.lines.forEach { line ->
                                    val t = (line.timeMs + lyricOffsetMs).coerceAtLeast(0L)
                                    val min = t / 60000
                                    val sec = (t % 60000) / 1000
                                    val cs = (t % 1000) / 10
                                    appendLine(String.format(Locale.US, "[%02d:%02d.%02d]%s", min, sec, cs, line.text))
                                }
                            }
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, lrc)
                            }
                            context.startActivity(Intent.createChooser(intent, "Export .LRC"))
                        }
                    }) {
                        Icon(Icons.Default.Share, contentDescription = null, tint = accentTeal, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Export .LRC", color = accentTeal, fontSize = 12.sp)
                    }
                }
                Slider(
                    value = lyricOffsetMs.toFloat(),
                    onValueChange = { onLyricOffsetChanged(((it / 100f).roundToInt() * 100L).coerceIn(-2000L, 2000L)) },
                    valueRange = -2000f..2000f,
                    colors = SliderDefaults.colors(thumbColor = accentTeal, activeTrackColor = accentTeal)
                )
            }

            // 6. Abyssal Ambient Mixer
            MaxDevSectionCard(title = "Abyssal Ambient Mixer") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("OFF", "OCEAN", "RAIN", "VINYL").forEach { mode ->
                        DeepDescentChip(
                            text = mode,
                            selected = ambientMode == mode,
                            onClick = { onAmbientModeChanged(mode) },
                            horizontalPadding = 10.dp, verticalPadding = 6.dp, fontSizeSp = 11f
                        )
                    }
                }
                if (ambientMode != "OFF") {
                    Spacer(Modifier.height(6.dp))
                    Text("Ambient Volume: ${(ambientVolume * 100).roundToInt()}%", style = DeepDescentTokens.ItemSubtitleStyle)
                    Slider(
                        value = ambientVolume,
                        onValueChange = onAmbientVolumeChanged,
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(thumbColor = accentTeal, activeTrackColor = accentTeal)
                    )
                }
            }

            // 7. LycSync Wallpaper-Independent Overlay & Lock-Screen
            MaxDevSectionCard(title = "LycSync Overlay & Lock-Screen") {
                Text(
                    text = "Keeps your own wallpaper — projects lyrics, spectrum & atmosphere over it.",
                    style = DeepDescentTokens.ItemSubtitleStyle.copy(fontSize = 11.sp)
                )
                MaxDevToggleRow(
                    title = "Home-Screen Overlay",
                    subtitle = if (android.provider.Settings.canDrawOverlays(context)) "Overlay permission granted" else "Tap to grant Draw Over Apps",
                    checked = lycOverlayEnabled,
                    onCheckedChange = { enable ->
                        if (enable && !android.provider.Settings.canDrawOverlays(context)) {
                            val intent = Intent(
                                android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                android.net.Uri.parse("package:${context.packageName}")
                            )
                            context.startActivity(intent)
                        } else {
                            onLycOverlayChanged(enable)
                        }
                    }
                )
                MaxDevToggleRow(
                    title = "Home Screen Only",
                    subtitle = if (lycHomeOnly) "Only on launcher (requires Usage Access)" else "Float over other apps while playing",
                    checked = lycHomeOnly,
                    onCheckedChange = { homeOnly ->
                        if (homeOnly && !com.example.spotifly.lycsync.DhwaniOverlayService.hasUsageAccess(context)) {
                            context.startActivity(Intent(android.provider.Settings.ACTION_USAGE_ACCESS_SETTINGS))
                        }
                        onLycHomeOnlyChanged(homeOnly)
                    }
                )
                Text("Atmosphere", style = DeepDescentTokens.ItemSubtitleStyle.copy(fontSize = 12.sp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("rain" to "Rain", "snow" to "Snow", "glow" to "Glow", "off" to "Off").forEach { (key, label) ->
                        DeepDescentChip(
                            text = label,
                            selected = lycSceneStyle == key,
                            onClick = { onLycSceneStyleChanged(key) },
                            horizontalPadding = 10.dp, verticalPadding = 6.dp, fontSizeSp = 11f
                        )
                    }
                }
                MaxDevToggleRow("28-Band Spectrum", "Show live frequency bars on overlay", lycShowSpectrum, onLycShowSpectrumChanged)
                MaxDevToggleRow("Synced Lyrics", "Show live lyric lines over wallpaper", lycShowLyrics, onLycShowLyricsChanged)
                Text("Lyric Position: ${(lycHeightFraction * 100).roundToInt()}%", style = DeepDescentTokens.ItemSubtitleStyle.copy(fontSize = 12.sp))
                Slider(
                    value = lycHeightFraction.coerceIn(0.15f, 0.82f),
                    onValueChange = onLycHeightFractionChanged,
                    valueRange = 0.15f..0.82f,
                    colors = SliderDefaults.colors(thumbColor = accentTeal, activeTrackColor = accentTeal)
                )
                Text("Lock-Screen Lyrics", style = DeepDescentTokens.ItemSubtitleStyle.copy(fontSize = 12.sp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("notification" to "Notif", "view" to "Lock View", "off" to "Off").forEach { (key, label) ->
                        DeepDescentChip(
                            text = label,
                            selected = lycLockMode == key,
                            onClick = { onLycLockModeChanged(key) },
                            horizontalPadding = 10.dp, verticalPadding = 6.dp, fontSizeSp = 11f
                        )
                    }
                    DeepDescentChip(
                        text = "Preview",
                        selected = false,
                        onClick = {
                            context.startActivity(
                                Intent(context, com.example.spotifly.lycsync.DhwaniLockActivity::class.java)
                                    .putExtra(com.example.spotifly.lycsync.DhwaniLockActivity.EXTRA_PREVIEW, true)
                            )
                        },
                        horizontalPadding = 10.dp, verticalPadding = 6.dp, fontSizeSp = 11f
                    )
                }
            }

            // 8. Secret Max-Dev Palettes
            MaxDevSectionCard(title = "Secret Palettes & Telemetry HUD") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "DEFAULT" to "Deep",
                        "BIOLUMINESCENT" to "Bio",
                        "VOID_OLED" to "OLED",
                        "SOLAR_CRIMSON" to "Solar"
                    ).forEach { (key, label) ->
                        DeepDescentChip(
                            text = label,
                            selected = secretPalette == key,
                            onClick = { onSecretPaletteChanged(key) },
                            horizontalPadding = 10.dp, verticalPadding = 6.dp, fontSizeSp = 11f
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                MaxDevToggleRow(
                    "Live Telemetry HUD",
                    "FPS, Bass %, Speed/Pitch & Session $audioSessionId",
                    telemetryHudEnabled,
                    onTelemetryHudChanged
                )
            }
        }
    }
}

@Composable
fun MaxDevTelemetryHud(
    playbackState: PlaybackState,
    pitchSemitones: Float,
    modifier: Modifier = Modifier
) {
    val engine = remember { MaxDevAudioEngine.getInstance() }
    val bassEnergy by engine.bassEnergy.collectAsState()
    val sessionId by engine.audioSessionId.collectAsState()
    var fps by remember { mutableIntStateOf(60) }

    LaunchedEffect(Unit) {
        var frames = 0
        var lastNs = 0L
        while (true) {
            withFrameNanos { ns ->
                if (lastNs == 0L) lastNs = ns
                frames++
                val diff = ns - lastNs
                if (diff >= 1_000_000_000L) {
                    fps = ((frames * 1_000_000_000L) / diff).toInt().coerceIn(0, 120)
                    frames = 0
                    lastNs = ns
                }
            }
        }
    }

    Row(
        modifier = modifier
            .statusBarsPadding()
            .padding(top = 6.dp, end = 10.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xD9020818))
            .border(1.dp, DeepDescentTokens.AccentTeal.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "${fps}fps",
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 11.sp,
            color = DeepDescentTokens.AccentTeal,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "${String.format(Locale.US, "%.2fx", playbackState.playbackSpeed)} ${String.format(Locale.US, "%+.0fst", pitchSemitones)}",
            fontFamily = InterFontFamily,
            fontSize = 10.sp,
            color = DeepDescentTokens.TextPrimary
        )
        Text(
            text = "Bass ${(bassEnergy * 100).roundToInt()}% · S$sessionId",
            fontFamily = InterFontFamily,
            fontSize = 10.sp,
            color = DeepDescentTokens.TextSubtext
        )
    }
}

@Composable
private fun MaxDevSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(DeepDescentTokens.GlassFill)
            .border(1.dp, DeepDescentTokens.GlassBorderSubtle, RoundedCornerShape(20.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = title,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = DeepDescentTokens.AccentTeal
        )
        content()
    }
}

@Composable
private fun MaxDevToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = DeepDescentTokens.ItemTitleStyle.copy(fontSize = 14.sp))
            Text(subtitle, style = DeepDescentTokens.ItemSubtitleStyle.copy(fontSize = 11.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Box(
            modifier = Modifier
                .size(width = 48.dp, height = 28.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (checked) DeepDescentTokens.AccentTeal else Color(0x40FFFFFF))
                .padding(3.dp),
            contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(DeepDescentTokens.TextPrimary)
            )
        }
    }
}
