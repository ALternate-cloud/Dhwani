package com.example.spotifly.lycsync

import android.app.Activity
import android.app.KeyguardManager
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Canvas
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.FrameLayout

/**
 * Wallpaper-independent lock-screen presentation: keeps the user's own
 * lock-screen wallpaper visible via FLAG_SHOW_WALLPAPER and renders synced
 * lyrics, 28-band spectrum, and atmosphere on top.
 */
class DhwaniLockActivity : Activity() {

    private val main = Handler(Looper.getMainLooper())
    private lateinit var musicView: LockCanvasView
    private var resumed = false
    private var preview = false

    private val check = object : Runnable {
        override fun run() {
            val locked = (getSystemService(KEYGUARD_SERVICE) as KeyguardManager).isKeyguardLocked
            if (!preview && (!locked || !LycSyncBridge.isPlaying)) {
                finishAndRemoveTask()
                return
            }
            main.postDelayed(this, 400L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        preview = intent.getBooleanExtra(EXTRA_PREVIEW, false)
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
        }
        @Suppress("DEPRECATION")
        window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)

        val root = FrameLayout(this)
        musicView = LockCanvasView()
        root.addView(musicView, FrameLayout.LayoutParams(-1, -1))

        val close = Button(this).apply {
            text = if (preview) "Close preview" else "Show phone lock screen"
            isAllCaps = false
            setTextColor(Color.WHITE)
            backgroundTintList = ColorStateList.valueOf(0xAA081430.toInt())
            setOnClickListener { finishAndRemoveTask() }
        }
        val params = FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL).apply {
            bottomMargin = Math.round(56f * resources.displayMetrics.density)
        }
        root.addView(close, params)
        setContentView(root)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        preview = intent.getBooleanExtra(EXTRA_PREVIEW, false)
    }

    override fun onResume() {
        super.onResume()
        resumed = true
        musicView.invalidate()
        main.post(check)
    }

    override fun onPause() {
        resumed = false
        main.removeCallbacks(check)
        super.onPause()
    }

    private inner class LockCanvasView : View(this@DhwaniLockActivity) {
        private val renderer = LycSyncSceneRenderer(this@DhwaniLockActivity)
        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            if (!resumed) return
            renderer.draw(canvas, preview = preview)
            postInvalidateOnAnimation()
        }
    }

    companion object {
        const val EXTRA_PREVIEW = "preview"
    }
}
