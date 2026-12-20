package com.example.autoclicker

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class Ui(private val ctx: Context) {

    private val density = ctx.resources.displayMetrics.density

    fun dp(v: Int): Int = (v * density).toInt()

    fun bg(color: Int, radius: Int): GradientDrawable {
        val g = GradientDrawable()
        g.setColor(color)
        g.cornerRadius = dp(radius).toFloat()
        return g
    }

    fun lp(top: Int = 0, bottom: Int = 0): LinearLayout.LayoutParams {
        val p = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        p.setMargins(0, dp(top), 0, dp(bottom))
        return p
    }

    fun card(): LinearLayout {
        val c = LinearLayout(ctx)
        c.orientation = LinearLayout.VERTICAL
        c.background = bg(Color.WHITE, 22)
        c.elevation = dp(3).toFloat()
        c.setPadding(dp(18), dp(16), dp(18), dp(18))
        c.layoutParams = lp(0, 14)
        return c
    }

    fun title(text: String): TextView {
        val t = TextView(ctx)
        t.text = text
        t.textSize = 16f
        t.setTypeface(null, Typeface.BOLD)
        t.setTextColor(Color.parseColor("#283593"))
        t.setPadding(0, 0, 0, dp(10))
        return t
    }

    fun body(text: String): TextView {
        val t = TextView(ctx)
        t.text = text
        t.textSize = 14.5f
        t.setLineSpacing(0f, 1.25f)
        t.setTextColor(Color.parseColor("#455A64"))
        return t
    }

    fun btn(text: String, color: String): Button {
        val b = Button(ctx)
        b.text = text
        b.isAllCaps = false
        b.setTextColor(Color.WHITE)
        b.textSize = 15f
        b.setTypeface(null, Typeface.BOLD)
        b.background = bg(Color.parseColor(color), 16)
        b.stateListAnimator = null
        return b
    }
}
