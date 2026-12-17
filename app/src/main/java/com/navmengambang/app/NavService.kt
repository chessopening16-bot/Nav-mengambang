package com.navmengambang.app

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.LinearLayout
import android.widget.TextView

class NavService : AccessibilityService() {

    private var wm: WindowManager? = null
    private var box: LinearLayout? = null
    private lateinit var params: WindowManager.LayoutParams

    private var startX = 0
    private var startY = 0
    private var touchX = 0f
    private var touchY = 0f

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun tombol(label: String, aksi: Int): TextView {
        return TextView(this).apply {
            text = label
            textSize = 22f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(12), dp(16), dp(12))
            setOnClickListener { performGlobalAction(aksi) }
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val prefs = getSharedPreferences("nav", Context.MODE_PRIVATE)

        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.TOP or Gravity.START
        params.x = prefs.getInt("x", 100)
        params.y = prefs.getInt("y", 800)

        val latar = GradientDrawable().apply {
            setColor(Color.argb(210, 30, 30, 30))
            cornerRadius = dp(30).toFloat()
        }

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            background = latar
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(6), dp(2), dp(6), dp(2))
        }

        val pegangan = TextView(this).apply {
            text = "≡"
            textSize = 24f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(dp(14), dp(12), dp(14), dp(12))
            setOnTouchListener { _, e ->
                when (e.action) {
                    MotionEvent.ACTION_DOWN -> {
                        startX = params.x
                        startY = params.y
                        touchX = e.rawX
                        touchY = e.rawY
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params.x = startX + (e.rawX - touchX).toInt()
                        params.y = startY + (e.rawY - touchY).toInt()
                        wm?.updateViewLayout(box, params)
                    }
                    MotionEvent.ACTION_UP -> {
                        prefs.edit()
                            .putInt("x", params.x)
                            .putInt("y", params.y)
                            .apply()
                    }
                }
                true
            }
        }

        panel.addView(pegangan)
        panel.addView(tombol("■", GLOBAL_ACTION_RECENTS))
        panel.addView(tombol("●", GLOBAL_ACTION_HOME))
        panel.addView(tombol("◀", GLOBAL_ACTION_BACK))

        box = panel
        wm?.addView(panel, params)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {}

    override fun onDestroy() {
        box?.let { wm?.removeView(it) }
        box = null
        super.onDestroy()
    }
}
