package com.example.autoclicker

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Color
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class ClickService : AccessibilityService() {

    private lateinit var wm: WindowManager
    private var panel: View? = null
    private var target: View? = null
    private lateinit var panelParams: WindowManager.LayoutParams
    private lateinit var targetParams: WindowManager.LayoutParams
    private lateinit var startBtn: Button
    private val handler = Handler(Looper.getMainLooper())
    private var running = false

    private val clickRunnable = object : Runnable {
        override fun run() {
            if (!running) return
            doClick()
            handler.postDelayed(this, interval())
        }
    }

    private fun prefs() = getSharedPreferences("cfg", MODE_PRIVATE)
    private fun interval(): Long = prefs().getLong("interval", 1000L).coerceAtLeast(50L)
    private fun isDouble(): Boolean = prefs().getBoolean("double", false)

    override fun onServiceConnected() {
        super.onServiceConnected()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        if (panel == null) buildViews()
    }

    private fun buildViews() {
        val d = resources.displayMetrics.density

        // টার্গেট (লাল বৃত্ত) - যেখানে ক্লিক হবে
        val size = (60 * d).toInt()
        val circle = View(this)
        circle.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.argb(120, 255, 0, 0))
            setStroke((3 * d).toInt(), Color.RED)
        }
        targetParams = WindowManager.LayoutParams(
            size, size,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 300
            y = 600
        }
        makeDraggable(circle, circle, targetParams)
        wm.addView(circle, targetParams)
        target = circle

        // কন্ট্রোল প্যানেল
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.HORIZONTAL
        layout.setBackgroundColor(Color.argb(220, 30, 30, 30))
        layout.setPadding((6 * d).toInt(), (6 * d).toInt(), (6 * d).toInt(), (6 * d).toInt())

        val handle = TextView(this)
        handle.text = "☰"
        handle.textSize = 22f
        handle.setTextColor(Color.WHITE)
        handle.setPadding((10 * d).toInt(), 0, (14 * d).toInt(), 0)
        handle.gravity = Gravity.CENTER

        startBtn = Button(this)
        startBtn.text = "Start"
        startBtn.setOnClickListener { if (running) stopClicking() else startClicking() }

        layout.addView(handle)
        layout.addView(startBtn)

        panelParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 20
            y = 200
        }
        makeDraggable(handle, layout, panelParams)
        wm.addView(layout, panelParams)
        panel = layout
    }

    // handle ধরে টানলে view সরবে
    private fun makeDraggable(handle: View, view: View, params: WindowManager.LayoutParams) {
        var startX = 0
        var startY = 0
        var touchX = 0f
        var touchY = 0f
        handle.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = params.x
                    startY = params.y
                    touchX = e.rawX
                    touchY = e.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = startX + (e.rawX - touchX).toInt()
                    params.y = startY + (e.rawY - touchY).toInt()
                    wm.updateViewLayout(view, params)
                    true
                }
                else -> false
            }
        }
    }

    private fun startClicking() {
        running = true
        startBtn.text = "Stop"
        // চলার সময় টার্গেটের ওপর দিয়ে টাচ নিচের অ্যাপে যাবে
        targetParams.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
        wm.updateViewLayout(target, targetParams)
        handler.post(clickRunnable)
    }

    private fun stopClicking() {
        running = false
        handler.removeCallbacks(clickRunnable)
        startBtn.text = "Start"
        targetParams.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
        wm.updateViewLayout(target, targetParams)
    }

    private fun doClick() {
        val t = target ?: return
        val loc = IntArray(2)
        t.getLocationOnScreen(loc)
        val x = loc[0] + t.width / 2f
        val y = loc[1] + t.height / 2f
        val path = Path().apply { moveTo(x, y) }
        val builder = GestureDescription.Builder()
        builder.addStroke(GestureDescription.StrokeDescription(path, 0, 40))
        if (isDouble()) {
            builder.addStroke(GestureDescription.StrokeDescription(path, 120, 40))
        }
        dispatchGesture(builder.build(), null, null)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {
        if (running) stopClicking()
    }

    override fun onDestroy() {
        running = false
        handler.removeCallbacks(clickRunnable)
        try {
            panel?.let { wm.removeView(it) }
            target?.let { wm.removeView(it) }
        } catch (e: Exception) {
        }
        panel = null
        target = null
        super.onDestroy()
    }
}
