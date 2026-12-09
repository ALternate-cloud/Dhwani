package com.example.spotifly

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.spotifly.ui.components.DhwaniIntroSplash
import com.example.spotifly.data.deeplink.DeepLinkParser
import com.example.spotifly.data.deeplink.DeepLinkTarget
import com.example.spotifly.data.prefs.UserPreferencesManager
import com.example.spotifly.model.ThemeMode
import com.example.spotifly.theme.AccentThemes
import com.example.spotifly.theme.SpotiflyTheme

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    /** Inbound spotifly:// link waiting to be handled by the Compose tree. */
    private val pendingDeepLink = mutableStateOf<DeepLinkTarget?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        requestNotificationPermissionIfNeeded()
        // Only the first creation handles the intent: a rotation restores the
        // same intent and must not replay the deep link over the user's state.
        if (savedInstanceState == null) {
            pendingDeepLink.value = DeepLinkParser.parse(intent?.dataString)
        }

        val prefs = UserPreferencesManager.getInstance(applicationContext)

        setContent {
            val accentName by prefs.accentName.collectAsState()
            val themeMode by prefs.themeMode.collectAsState()
            val reduceMotionPref by prefs.reduceMotion.collectAsState()
            val motion3dEffects by prefs.motion3dEffects.collectAsState()
            val lyricOffsetMs by prefs.maxDevLyricOffsetMs.collectAsState()
            val secretPalette by prefs.maxDevSecretPalette.collectAsState()
            val audioReactive by prefs.maxDevAudioReactive.collectAsState()
            val maxDevReverb by prefs.maxDevReverbEnabled.collectAsState()
            val maxDevSpatial8D by prefs.maxDevSpatial8D.collectAsState()
            val maxDevAmbientMode by prefs.maxDevAmbientMode.collectAsState()
            val maxDevAmbientVol by prefs.maxDevAmbientVolume.collectAsState()
            val maxDevUnlocked by prefs.maxDevUnlocked.collectAsState()
            val lycOverlayEnabled by prefs.lycOverlayEnabled.collectAsState()
            val lycShowSpectrum by prefs.lycShowSpectrum.collectAsState()
            val bassEnergy by com.example.spotifly.player.MaxDevAudioEngine.getInstance().bassEnergy.collectAsState()

            val systemAnimatorScale = runCatching {
                android.provider.Settings.Global.getFloat(
                    contentResolver,
                    android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
                    1f
                )
            }.getOrDefault(1f)
            val reduceMotion = reduceMotionPref || systemAnimatorScale == 0f
            val powerManager = getSystemService(android.os.PowerManager::class.java)
            val lowPowerMode = powerManager?.isPowerSaveMode == true
            val accent = AccentThemes.find { it.name == accentName } ?: AccentThemes.first()

            LaunchedEffect(maxDevUnlocked, audioReactive, maxDevReverb, maxDevSpatial8D, maxDevAmbientMode, maxDevAmbientVol, lycOverlayEnabled, lycShowSpectrum, accent) {
                val engine = com.example.spotifly.player.MaxDevAudioEngine.getInstance()
                engine.setAudioReactive(maxDevUnlocked && (audioReactive || lycShowSpectrum))
                engine.setReverbAndSpatial(maxDevUnlocked && maxDevReverb, maxDevUnlocked && maxDevSpatial8D)
                engine.setAmbient(if (maxDevUnlocked) maxDevAmbientMode else "OFF", maxDevAmbientVol)
                com.example.spotifly.lycsync.LycSyncBridge.glowColor = android.graphics.Color.argb(
                    (accent.primary.alpha * 255f).toInt(),
                    (accent.primary.red * 255f).toInt(),
                    (accent.primary.green * 255f).toInt(),
                    (accent.primary.blue * 255f).toInt()
                )
                com.example.spotifly.lycsync.DhwaniOverlayService.sync(this@MainActivity, maxDevUnlocked && lycOverlayEnabled)
            }
            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (themeMode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> systemDark
            }

            // Status/navigation icons have to invert with the palette or they
            // disappear against the new background.
            LaunchedEffect(darkTheme) {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }

            SpotiflyTheme(
                accent = accent,
                darkTheme = darkTheme,
                reduceMotion = reduceMotion,
                motion3dEnabled = motion3dEffects && !reduceMotion,
                lowPowerMode = lowPowerMode,
                lyricOffsetMs = if (maxDevUnlocked) lyricOffsetMs else 0L,
                secretPalette = if (maxDevUnlocked) secretPalette else "DEFAULT",
                audioReactiveEnergy = if (maxDevUnlocked && audioReactive) bassEnergy else 0f
            ) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    var showIntroSplash by rememberSaveable { mutableStateOf(true) }
                    Box(modifier = Modifier.fillMaxSize()) {
                        MainNavigation(
                            deepLink = pendingDeepLink.value,
                            onDeepLinkConsumed = { pendingDeepLink.value = null }
                        )
                        if (showIntroSplash) {
                            DhwaniIntroSplash(
                                accentColor = accent.primary,
                                onFinished = { showIntroSplash = false }
                            )
                        }
                    }
                }
            }
        }
    }

    /**
     * singleTop means a second link arrives here instead of recreating the
     * activity, so playback and navigation state survive.
     */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        DeepLinkParser.parse(intent.dataString)?.let { pendingDeepLink.value = it }
    }

    /**
     * The media notification is the backbone of background playback. Without this
     * runtime request (Android 13+) the manifest permission alone does nothing and
     * the lock screen / notification controls never appear.
     */
    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val permission = Manifest.permission.POST_NOTIFICATIONS
        val granted = ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            notificationPermissionLauncher.launch(permission)
        }
    }
}
