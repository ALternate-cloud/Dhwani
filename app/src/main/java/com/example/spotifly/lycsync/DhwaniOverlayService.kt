package com.example.spotifly.lycsync

import android.app.AppOpsManager
import android.app.KeyguardManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.graphics.Canvas
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.os.Process
import android.os.SystemClock
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import com.example.spotifly.MainActivity
import com.example.spotifly.R
import com.example.spotifly.data.prefs.UserPreferencesManager

/**
 * Wallpaper-independent transparent touch-passthrough overlay service.
 * Projects synced lyrics, 28-band spectrum, and atmosphere over the user's
 * own home-screen wallpaper (and updates lock-screen lyrics).
 */
class DhwaniOverlayService : Service() {

    private val main = Handler(Looper.getMainLooper())
    private lateinit var prefs: UserPreferencesManager
    private lateinit var windows: WindowManager
    private lateinit var overlayView: OverlayCanvasView

    private var attached = false
    private var nextHomeCheck = 0L
    private var homeVisible = false
    private var lastReadUsage = 0L
    private var foregroundPkg = ""
    private var lockViewLaunched = false
    private var notificationKey = ""

    private val tick = Runnable { update() }

    override fun onCreate() {
        super.onCreate()
        prefs = UserPreferencesManager.getInstance(applicationContext)
        windows = getSystemService(WINDOW_SERVICE) as WindowManager
        overlayView = OverlayCanvasView(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        prepareChannels()
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(NOTIF_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIF_ID, notification)
        }
        running = true
        main.removeCallbacks(tick)
        update()
        return START_STICKY
    }

    private fun prepareChannels() {
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(CH_OVERLAY, "Dhwani Overlay", NotificationManager.IMPORTANCE_LOW)
            )
            val lyrics = NotificationChannel(CH_LYRICS, "Lock-Screen Lyrics", NotificationManager.IMPORTANCE_DEFAULT).apply {
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                setSound(null, null)
                enableVibration(false)
            }
            manager.createNotificationChannel(lyrics)
        }
    }

    private fun buildNotification(): Notification {
        val mode = prefs.lycLockMode.value
        val showLyrics = mode != "off"
        val title = if (showLyrics && LycSyncBridge.title.isNotBlank()) LycSyncBridge.title else "Dhwani Overlay"
        val body = if (showLyrics) {
            LycSyncBridge.activeLyric.ifBlank { LycSyncBridge.artist.ifBlank { "Play music for synced lyrics" } }
        } else {
            "Wallpaper-independent lyrics & atmosphere"
        }
        val openIntent = if (mode == "view") {
            Intent(this, DhwaniLockActivity::class.java)
        } else {
            Intent(this, MainActivity::class.java)
        }
        val openPi = PendingIntent.getActivity(this, 0, openIntent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val stopPi = PendingIntent.getService(
            this, 1, Intent(this, DhwaniOverlayService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val lockPi = PendingIntent.getActivity(
            this, 2, Intent(this, DhwaniLockActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        notificationKey = "$mode|$title|$body"
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, if (showLyrics) CH_LYRICS else CH_OVERLAY)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        return builder
            .setSmallIcon(R.drawable.ic_widget_music_note)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(Notification.BigTextStyle().bigText(body))
            .setVisibility(if (showLyrics) Notification.VISIBILITY_PUBLIC else Notification.VISIBILITY_PRIVATE)
            .setContentIntent(openPi)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .addAction(Notification.Action.Builder(null, "Lock View", lockPi).build())
            .addAction(Notification.Action.Builder(null, "Stop", stopPi).build())
            .build()
    }

    private fun updateLockScreen() {
        val mode = prefs.lycLockMode.value
        val showLyrics = mode != "off"
        val title = if (showLyrics && LycSyncBridge.title.isNotBlank()) LycSyncBridge.title else "Dhwani Overlay"
        val body = if (showLyrics) {
            LycSyncBridge.activeLyric.ifBlank { LycSyncBridge.artist.ifBlank { "Play music for synced lyrics" } }
        } else {
            "Wallpaper-independent lyrics & atmosphere"
        }
        if ("$mode|$title|$body" != notificationKey) {
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).notify(NOTIF_ID, buildNotification())
        }
        val awake = (getSystemService(POWER_SERVICE) as PowerManager).isInteractive
        val locked = (getSystemService(KEYGUARD_SERVICE) as KeyguardManager).isKeyguardLocked
        if (!awake || !locked || mode != "view") lockViewLaunched = false
        if (awake && locked && LycSyncBridge.isPlaying && mode == "view" && !lockViewLaunched) {
            lockViewLaunched = true
            runCatching {
                startActivity(Intent(this, DhwaniLockActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
    }

    private fun isHomeVisible(): Boolean {
        val awake = (getSystemService(POWER_SERVICE) as PowerManager).isInteractive
        val locked = (getSystemService(KEYGUARD_SERVICE) as KeyguardManager).isKeyguardLocked
        if (!awake || locked) return false
        if (!prefs.lycHomeOnly.value) {
            // Float everywhere except inside Dhwani itself when homeOnly is off
            return !isDhwaniForeground()
        }
        if (!hasUsageAccess(this)) return false
        val now = System.currentTimeMillis()
        val usage = getSystemService(USAGE_STATS_SERVICE) as UsageStatsManager
        val events = usage.queryEvents(if (lastReadUsage == 0L) now - 3_600_000L else minOf(lastReadUsage, now), now)
        lastReadUsage = now - 100L
        val event = UsageEvents.Event()
        while (events != null && events.hasNextEvent()) {
            events.getNextEvent(event)
            when (event.eventType) {
                UsageEvents.Event.MOVE_TO_FOREGROUND -> foregroundPkg = event.packageName ?: ""
                UsageEvents.Event.MOVE_TO_BACKGROUND -> if (foregroundPkg == event.packageName) foregroundPkg = ""
            }
        }
        val home = packageManager.resolveActivity(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),
            PackageManager.MATCH_DEFAULT_ONLY
        )
        return home?.activityInfo?.packageName == foregroundPkg
    }

    private fun isDhwaniForeground(): Boolean {
        if (!hasUsageAccess(this)) return false
        val now = System.currentTimeMillis()
        val usage = getSystemService(USAGE_STATS_SERVICE) as UsageStatsManager
        val events = usage.queryEvents(if (lastReadUsage == 0L) now - 3_600_000L else minOf(lastReadUsage, now), now)
        lastReadUsage = now - 100L
        val event = UsageEvents.Event()
        while (events != null && events.hasNextEvent()) {
            events.getNextEvent(event)
            when (event.eventType) {
                UsageEvents.Event.MOVE_TO_FOREGROUND -> foregroundPkg = event.packageName ?: ""
                UsageEvents.Event.MOVE_TO_BACKGROUND -> if (foregroundPkg == event.packageName) foregroundPkg = ""
            }
        }
        return foregroundPkg == packageName
    }

    private fun update() {
        if (!Settings.canDrawOverlays(this) || !prefs.lycOverlayEnabled.value) {
            stopSelf()
            return
        }
        updateLockScreen()
        val now = SystemClock.elapsedRealtime()
        if (now >= nextHomeCheck) {
            homeVisible = isHomeVisible()
            nextHomeCheck = now + 400L
        }
        val show = homeVisible && LycSyncBridge.isPlaying
        if (show && !attached) {
            val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            }
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.TOP or Gravity.START
                alpha = 0.72f
            }
            try {
                windows.addView(overlayView, params)
                attached = true
            } catch (_: RuntimeException) {
                stopSelf()
                return
            }
        }
        if (!show) hideOverlay()
        if (attached) overlayView.invalidate()
        main.postDelayed(tick, 350L)
    }

    private fun hideOverlay() {
        if (attached) {
            runCatching { windows.removeView(overlayView) }
            attached = false
        }
    }

    override fun onDestroy() {
        main.removeCallbacks(tick)
        hideOverlay()
        running = false
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private inner class OverlayCanvasView(context: Context) : View(context) {
        private val renderer = LycSyncSceneRenderer(context)
        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            if (!attached) return
            renderer.draw(canvas, preview = false)
            if (attached) postInvalidateOnAnimation()
        }
    }

    companion object {
        const val ACTION_STOP = "com.example.spotifly.lycsync.STOP_OVERLAY"
        private const val CH_OVERLAY = "dhwani_overlay"
        private const val CH_LYRICS = "dhwani_lyric_lines"
        private const val NOTIF_ID = 404

        @Volatile
        var running = false
            private set

        fun hasUsageAccess(context: Context): Boolean {
            val ops = context.getSystemService(APP_OPS_SERVICE) as AppOpsManager
            val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ops.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
            } else {
                @Suppress("DEPRECATION")
                ops.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
            }
            return mode == AppOpsManager.MODE_ALLOWED
        }

        fun sync(context: Context, enabled: Boolean) {
            val intent = Intent(context, DhwaniOverlayService::class.java)
            if (enabled && Settings.canDrawOverlays(context)) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            } else {
                context.stopService(intent)
            }
        }
    }
}
