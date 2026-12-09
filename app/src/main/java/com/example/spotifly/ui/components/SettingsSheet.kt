package com.example.spotifly.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spotifly.BuildConfig
import com.example.spotifly.model.StreamQuality
import com.example.spotifly.model.ThemeMode
import com.example.spotifly.theme.AccentTheme
import com.example.spotifly.theme.AccentThemes
import com.example.spotifly.theme.DeepDescentTokens
import com.example.spotifly.theme.InterFontFamily
import com.example.spotifly.theme.LocalMotion3DEnabled
import com.example.spotifly.theme.LocalReduceMotion
import com.example.spotifly.theme.SpaceGroteskFontFamily
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    currentAccent: AccentTheme,
    autoplayEnabled: Boolean,
    downloadedCount: Int,
    downloadedBytes: Long,
    onAccentSelected: (AccentTheme) -> Unit,
    onAutoplayChanged: (Boolean) -> Unit,
    onClearSearchHistory: () -> Unit,
    onClearRecentlyPlayed: () -> Unit,
    onDismiss: () -> Unit,
    playbackSpeed: Float = 1f,
    onSpeedSelected: (Float) -> Unit = {},
    onOpenAudioSettings: () -> Unit = {},
    onOpenStats: () -> Unit = {},
    onOpenAbout: () -> Unit = {},
    onOpenDiscover: () -> Unit = {},
    onOpenStorageDashboard: () -> Unit = {},
    themeMode: ThemeMode = ThemeMode.DARK,
    onThemeModeSelected: (ThemeMode) -> Unit = {},
    hideExplicit: Boolean = false,
    onHideExplicitChanged: (Boolean) -> Unit = {},
    reduceMotion: Boolean = false,
    onReduceMotionChanged: (Boolean) -> Unit = {},
    motion3dEffects: Boolean = true,
    onMotion3dEffectsChanged: (Boolean) -> Unit = {},
    streamQuality: StreamQuality = StreamQuality.AUTO,
    onStreamQualitySelected: (StreamQuality) -> Unit = {},
    dataSaver: Boolean = false,
    onDataSaverChanged: (Boolean) -> Unit = {},
    offlineMode: Boolean = false,
    onOfflineModeChanged: (Boolean) -> Unit = {},
    cacheBytes: Long = 0L,
    onClearCache: () -> Unit = {},
    accountSection: @Composable () -> Unit = {},
    currentVersionName: String = BuildConfig.VERSION_NAME,
    updateStatusText: String? = null,
    isCheckingUpdate: Boolean = false,
    onCheckForUpdates: () -> Unit = {},
    maxDevUnlocked: Boolean = false,
    onUnlockMaxDev: () -> Unit = {},
    onOpenMaxDev: () -> Unit = {},
    isVisible: Boolean = true
) {
    var crossfadeSeconds by remember { mutableFloatStateOf(6f) }
    var devTapCount by remember { mutableIntStateOf(0) }
    var showPasswordDialog by remember { mutableStateOf(false) }

    if (showPasswordDialog) {
        MaxDevPasswordDialog(
            onUnlocked = {
                showPasswordDialog = false
                devTapCount = 0
                onUnlockMaxDev()
                onOpenMaxDev()
            },
            onDismiss = {
                showPasswordDialog = false
                devTapCount = 0
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(DeepDescentTokens.DepthGradientBrush)
    ) {
        DeepDescentRays(height = 420.dp, alpha = 0.08f, isVisible = isVisible)
        DeepDescentBubbles(isVisible = isVisible)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top bar: Back button + Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(DeepDescentTokens.GlassFill)
                        .border(1.dp, Color(0x667FE7F5), CircleShape)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = DeepDescentTokens.TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Text(
                    text = "Settings",
                    style = DeepDescentTokens.ScreenTitleStyle,
                    modifier = Modifier.clickable {
                        if (maxDevUnlocked) {
                            onOpenMaxDev()
                        } else {
                            devTapCount++
                            if (devTapCount >= 5) {
                                showPasswordDialog = true
                            }
                        }
                    }
                )
            }

            // 70dp 3D Cube rotating X and Y 0 -> 360 in 10s linear
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clickable {
                        if (maxDevUnlocked) {
                            onOpenMaxDev()
                        } else {
                            devTapCount++
                            if (devTapCount >= 5) {
                                showPasswordDialog = true
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                DeepDescentCube(isVisible = isVisible)
            }

            if (!maxDevUnlocked && devTapCount in 2..4) {
                Text(
                    text = "${5 - devTapCount} taps away from Max-Dev Mode",
                    style = DeepDescentTokens.DepthLabelStyle,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            if (maxDevUnlocked) {
                DeepSettingsNavRow(
                    icon = Icons.Default.GraphicEq,
                    title = "Max-Dev Lab",
                    subtitle = "Slowed+Reverb, 8D Orbit, Live FFT, VibeRanker, HUD",
                    onClick = onOpenMaxDev
                )
            }

            // Primary Deep Descent Settings Rows (60dp high, 20dp radius)
            DeepSettingsNavRow(
                title = "Audio quality",
                subtitle = streamQuality.label,
                onClick = { onStreamQualitySelected(streamQuality.next()) }
            )

            DeepSettingsNavRow(
                title = "Equalizer",
                subtitle = "5-band EQ & audio effects",
                onClick = onOpenAudioSettings
            )

            // Crossfade slider row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(DeepDescentTokens.GlassFill)
                    .border(1.dp, DeepDescentTokens.GlassBorderSubtle, RoundedCornerShape(20.dp))
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(modifier = Modifier.width(104.dp)) {
                    Text(
                        text = "Crossfade",
                        style = DeepDescentTokens.ItemTitleStyle.copy(fontSize = 14.sp),
                        maxLines = 1
                    )
                    Text(
                        text = "${crossfadeSeconds.roundToInt()} seconds",
                        style = DeepDescentTokens.ItemSubtitleStyle.copy(fontSize = 12.sp),
                        maxLines = 1
                    )
                }
                Slider(
                    value = crossfadeSeconds,
                    onValueChange = { crossfadeSeconds = it },
                    valueRange = 0f..12f,
                    colors = SliderDefaults.colors(
                        thumbColor = DeepDescentTokens.AccentTeal,
                        activeTrackColor = DeepDescentTokens.AccentTeal,
                        inactiveTrackColor = Color(0x33FFFFFF)
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            DeepSettingsToggleRow(
                title = "Download on Wi-Fi only",
                subtitle = "Save mobile data",
                checked = dataSaver,
                onCheckedChange = onDataSaverChanged
            )

            DeepSettingsToggleRow(
                title = "3D motion effects",
                subtitle = "Depth, tilt and bubbles",
                checked = motion3dEffects,
                onCheckedChange = onMotion3dEffectsChanged
            )

            DeepSettingsToggleRow(
                title = "Reduce motion",
                subtitle = "Freeze animations at start frame",
                checked = reduceMotion,
                onCheckedChange = onReduceMotionChanged
            )

            Spacer(modifier = Modifier.height(8.dp))

            accountSection()

            // Accent picker
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(DeepDescentTokens.GlassFill)
                    .border(1.dp, DeepDescentTokens.GlassBorderSubtle, RoundedCornerShape(20.dp))
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = null,
                        tint = DeepDescentTokens.AccentTeal,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Accent color",
                            style = DeepDescentTokens.ItemTitleStyle.copy(fontSize = 14.sp)
                        )
                        Text(
                            text = currentAccent.name,
                            style = DeepDescentTokens.ItemSubtitleStyle.copy(fontSize = 12.sp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AccentThemes.forEach { accent ->
                        val isSelected = accent.name == currentAccent.name
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(accent.primary)
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) DeepDescentTokens.TextPrimary else DeepDescentTokens.GlassBorder,
                                    shape = CircleShape
                                )
                                .clickable { onAccentSelected(accent) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = Color.Black,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Theme mode
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(DeepDescentTokens.GlassFill)
                    .border(1.dp, DeepDescentTokens.GlassBorderSubtle, RoundedCornerShape(20.dp))
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.DarkMode,
                        contentDescription = null,
                        tint = DeepDescentTokens.AccentTeal,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Theme · ${themeMode.label}",
                        style = DeepDescentTokens.ItemTitleStyle.copy(fontSize = 14.sp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        DeepDescentChip(
                            text = mode.label,
                            selected = mode == themeMode,
                            onClick = { onThemeModeSelected(mode) },
                            horizontalPadding = 12.dp,
                            verticalPadding = 6.dp,
                            fontSizeSp = 12f
                        )
                    }
                }
            }

            DeepSettingsToggleRow(
                icon = Icons.Default.AllInclusive,
                title = "Autoplay similar songs",
                subtitle = "Queues next matching track automatically",
                checked = autoplayEnabled,
                onCheckedChange = onAutoplayChanged
            )

            DeepSettingsToggleRow(
                icon = Icons.Default.VisibilityOff,
                title = "Hide explicit content",
                subtitle = "Filter explicit tracks in library and search",
                checked = hideExplicit,
                onCheckedChange = onHideExplicitChanged
            )

            DeepSettingsToggleRow(
                icon = Icons.Default.WifiOff,
                title = "Offline mode",
                subtitle = "Use downloaded music only",
                checked = offlineMode,
                onCheckedChange = onOfflineModeChanged
            )

            // Playback speed
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(DeepDescentTokens.GlassFill)
                    .border(1.dp, DeepDescentTokens.GlassBorderSubtle, RoundedCornerShape(20.dp))
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Speed,
                        contentDescription = null,
                        tint = DeepDescentTokens.AccentTeal,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Playback speed",
                        style = DeepDescentTokens.ItemTitleStyle.copy(fontSize = 14.sp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SPEED_OPTIONS.forEach { (speed, label) ->
                        val isSelected = kotlin.math.abs(speed - playbackSpeed) < 0.01f
                        DeepDescentChip(
                            text = label,
                            selected = isSelected,
                            onClick = { onSpeedSelected(speed) },
                            horizontalPadding = 10.dp,
                            verticalPadding = 6.dp,
                            fontSizeSp = 12f
                        )
                    }
                }
            }

            DeepSettingsNavRow(
                icon = Icons.Default.BarChart,
                title = "Your listening",
                subtitle = "Top tracks, artists and minutes played",
                onClick = onOpenStats
            )

            DeepSettingsNavRow(
                icon = Icons.Default.DownloadDone,
                title = "Storage & Cache Dashboard",
                subtitle = "$downloadedCount downloaded • ${formatBytes(downloadedBytes)} + ${formatBytes(cacheBytes)} cache",
                onClick = onOpenStorageDashboard
            )

            DeepSettingsNavRow(
                icon = Icons.Default.CleaningServices,
                title = "Clear image cache",
                subtitle = "${formatBytes(cacheBytes)} used by artwork",
                onClick = onClearCache
            )

            DeepSettingsNavRow(
                icon = Icons.Default.DeleteSweep,
                title = "Clear search history",
                subtitle = "Remove recent searches",
                onClick = {
                    onClearSearchHistory()
                    onDismiss()
                }
            )

            DeepSettingsNavRow(
                icon = Icons.Default.History,
                title = "Clear recently played",
                subtitle = "Reset listening history",
                onClick = {
                    onClearRecentlyPlayed()
                    onDismiss()
                }
            )

            // App updates
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(DeepDescentTokens.GlassFill)
                    .border(1.dp, DeepDescentTokens.GlassBorderSubtle, RoundedCornerShape(20.dp))
                    .clickable(enabled = !isCheckingUpdate, onClick = onCheckForUpdates)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.SystemUpdate,
                    contentDescription = null,
                    tint = DeepDescentTokens.AccentTeal,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Check for updates",
                        style = DeepDescentTokens.ItemTitleStyle.copy(fontSize = 14.sp),
                        maxLines = 1
                    )
                    Text(
                        text = when {
                            isCheckingUpdate -> "Checking for updates…"
                            !updateStatusText.isNullOrBlank() -> updateStatusText
                            else -> "Version $currentVersionName"
                        },
                        style = DeepDescentTokens.ItemSubtitleStyle.copy(fontSize = 12.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (isCheckingUpdate) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = DeepDescentTokens.AccentTeal,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Check",
                        fontFamily = InterFontFamily,
                        color = DeepDescentTokens.AccentTeal,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            DeepSettingsNavRow(
                icon = Icons.Default.Info,
                title = "About & legal",
                subtitle = "Audio sources, local data, clean-room notes",
                onClick = onOpenAbout
            )

            DeepSettingsNavRow(
                icon = Icons.Default.GraphicEq,
                title = "Discover & Onboarding Experience",
                subtitle = "Explore the discovery screen",
                onClick = onOpenDiscover
            )
        }
    }
}

/**
 * 70dp 3D Cube drawn with Canvas paths: 6 teal-outlined faces (2dp border, 12% teal fill),
 * rotating on X and Y from 0 to 360 degrees in 10s linear forever, perspective ~600.
 */
@Composable
private fun DeepDescentCube(isVisible: Boolean) {
    val reduceMotion = LocalReduceMotion.current
    val motion3d = LocalMotion3DEnabled.current
    val enabled = !reduceMotion && motion3d
    val clockMs = rememberDeepDescentClockMs(isVisible = isVisible, enabled = enabled)
    val p = if (enabled) phaseFor(clockMs, periodMs = 10000) else 0f
    val angleRad = (p * 2.0 * PI).toFloat()
    val accentTeal = DeepDescentTokens.AccentTeal

    Canvas(modifier = Modifier.size(96.dp)) {
        val half = 35.dp.toPx() // 70dp cube -> half-side = 35dp
        val perspective = 600f

        val cosX = cos(angleRad)
        val sinX = sin(angleRad)
        val cosY = cos(angleRad)
        val sinY = sin(angleRad)

        data class Vec3(val x: Float, val y: Float, val z: Float)

        val vertices = listOf(
            Vec3(-half, -half, -half),
            Vec3(half, -half, -half),
            Vec3(half, half, -half),
            Vec3(-half, half, -half),
            Vec3(-half, -half, half),
            Vec3(half, -half, half),
            Vec3(half, half, half),
            Vec3(-half, half, half)
        ).map { v ->
            // Rotate X then Rotate Y
            val y1 = v.y * cosX - v.z * sinX
            val z1 = v.y * sinX + v.z * cosX
            val x2 = v.x * cosY + z1 * sinY
            val z2 = -v.x * sinY + z1 * cosY
            Vec3(x2, y1, z2)
        }

        val faces = listOf(
            listOf(4, 5, 6, 7), // front
            listOf(0, 1, 2, 3), // back
            listOf(1, 5, 6, 2), // right
            listOf(0, 4, 7, 3), // left
            listOf(3, 2, 6, 7), // bottom
            listOf(0, 1, 5, 4)  // top
        ).sortedBy { face ->
            face.sumOf { vertices[it].z.toDouble() } / 4.0
        }

        val cx = size.width / 2f
        val cy = size.height / 2f
        val fillColor = accentTeal.copy(alpha = 0.12f)
        val stroke = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round)

        val path = Path()
        for (face in faces) {
            path.reset()
            face.forEachIndexed { i, idx ->
                val v = vertices[idx]
                val scale = perspective / (perspective - v.z)
                val sx = cx + v.x * scale
                val sy = cy + v.y * scale
                if (i == 0) path.moveTo(sx, sy) else path.lineTo(sx, sy)
            }
            path.close()
            drawPath(path = path, color = fillColor)
            drawPath(path = path, color = accentTeal, style = stroke)
        }
    }
}

@Composable
private fun DeepSettingsNavRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    icon: ImageVector? = null
) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .clip(shape)
            .background(DeepDescentTokens.GlassFill)
            .border(1.dp, DeepDescentTokens.GlassBorderSubtle, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = DeepDescentTokens.AccentTeal,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = DeepDescentTokens.ItemTitleStyle.copy(fontSize = 14.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = DeepDescentTokens.ItemSubtitleStyle.copy(fontSize = 12.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = DeepDescentTokens.TextSubtext,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun DeepSettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: ImageVector? = null
) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .clip(shape)
            .background(DeepDescentTokens.GlassFill)
            .border(1.dp, DeepDescentTokens.GlassBorderSubtle, shape)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = DeepDescentTokens.AccentTeal,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = DeepDescentTokens.ItemTitleStyle.copy(fontSize = 14.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = DeepDescentTokens.ItemSubtitleStyle.copy(fontSize = 12.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        // 48 x 28dp pill toggle, teal when on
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

private val SPEED_OPTIONS = listOf(
    0.75f to "0.75x",
    1f to "1x",
    1.25f to "1.25x",
    1.5f to "1.5x",
    2f to "2x"
)

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0) return "0 MB"
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb >= 1024) {
        String.format(Locale.US, "%.1f GB", mb / 1024)
    } else {
        String.format(Locale.US, "%.0f MB", mb)
    }
}
