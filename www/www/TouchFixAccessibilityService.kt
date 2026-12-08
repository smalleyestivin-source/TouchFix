package com.smalley.touchfix

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.FrameLayout

class TouchFixAccessibilityService : AccessibilityService() {
    private lateinit var wm: WindowManager
    private var leftOverlay: View? = null
    private var rightOverlay: View? = null
    private var screenW = 0
    private var screenH = 0
    private var bandWidth = 0
    private var active = false

    override fun onServiceConnected() {
        super.onServiceConnected()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val metrics = resources.displayMetrics
        screenW = metrics.widthPixels
        screenH = metrics.heightPixels
        bandWidth = (screenW * 0.16f).toInt().coerceAtLeast(72)
        if (getSharedPreferences("touchfix", MODE_PRIVATE).getBoolean("enabled", false)) {
            enableMapping()
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() { disableMapping() }

    fun enableMapping() {
        if (active || !::wm.isInitialized) return
        leftOverlay = makeEdgeView(isLeft = true)
        rightOverlay = makeEdgeView(isLeft = false)
        val type = WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY
        val flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
        val leftParams = WindowManager.LayoutParams(
            bandWidth, WindowManager.LayoutParams.MATCH_PARENT, type, flags, PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.LEFT or Gravity.TOP }
        val rightParams = WindowManager.LayoutParams(
            bandWidth, WindowManager.LayoutParams.MATCH_PARENT, type, flags, PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.RIGHT or Gravity.TOP }
        try {
            wm.addView(leftOverlay, leftParams)
            wm.addView(rightOverlay, rightParams)
            active = true
            getSharedPreferences("touchfix", MODE_PRIVATE).edit().putBoolean("enabled", true).apply()
        } catch (_: Exception) {
            disableMapping()
        }
    }

    private fun makeEdgeView(isLeft: Boolean): View {
        return FrameLayout(this).apply {
            setBackgroundColor(android.graphics.Color.TRANSPARENT)
            var downX = 0f
            var downY = 0f
            var lastX = 0f
            var lastY = 0f
            setOnTouchListener { _, event ->
                val targetX = if (isLeft) bandWidth + dp(18) else screenW - bandWidth - dp(18)
                val mappedX = targetX.toFloat()
                val mappedY = event.rawY.coerceIn(dp(8).toFloat(), (screenH - dp(8)).toFloat())
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> {
                        downX = mappedX; downY = mappedY
                        lastX = mappedX; lastY = mappedY
                        dispatchLine(mappedX, mappedY, mappedX, mappedY, 70)
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val newY = mappedY
                        dispatchLine(lastX, lastY, mappedX, newY, 45)
                        lastX = mappedX; lastY = newY
                    }
                    MotionEvent.ACTION_UP -> {
                        dispatchLine(lastX, lastY, mappedX, mappedY, 45)
                    }
                }
                true
            }
        }
    }

    private fun dispatchLine(x1: Float, y1: Float, x2: Float, y2: Float, duration: Long) {
        if (Build.VERSION.SDK_INT < 24) return
        val path = Path().apply { moveTo(x1, y1); lineTo(x2, y2) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, duration.coerceAtLeast(1)))
            .build()
        dispatchGesture(gesture, null, null)
    }

    fun disableMapping() {
        try { leftOverlay?.let { wm.removeView(it) } } catch (_: Exception) {}
        try { rightOverlay?.let { wm.removeView(it) } } catch (_: Exception) {}
        leftOverlay = null; rightOverlay = null; active = false
        getSharedPreferences("touchfix", MODE_PRIVATE).edit().putBoolean("enabled", false).apply()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
