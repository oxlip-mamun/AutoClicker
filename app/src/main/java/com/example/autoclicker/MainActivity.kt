package com.example.autoclicker

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var statusView: TextView
    private lateinit var statusBox: LinearLayout
    private var density = 1f

    private fun dp(v: Int): Int = (v * density).toInt()

    private fun bg(color: Int, radius: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }

    private fun lp(top: Int = 0, bottom: Int = 0): LinearLayout.LayoutParams {
        val p = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        p.setMargins(0, dp(top), 0, dp(bottom))
        return p
    }

    private fun card(): LinearLayout {
        val c = LinearLayout(this)
        c.orientation = LinearLayout.VERTICAL
        c.background = bg(Color.WHITE, 20)
        c.elevation = dp(3).toFloat()
        c.setPadding(dp(18), dp(16), dp(18), dp(18))
        c.layoutParams = lp(0, 14)
        return c
    }

    private fun title(text: String): TextView {
        val t = TextView(this)
        t.text = text
        t.textSize = 16f
        t.setTypeface(null, Typeface.BOLD)
        t.setTextColor(Color.parseColor("#283593"))
        t.setPadding(0, 0, 0, dp(10))
        return t
    }

    private fun body(text: String): TextView {
        val t = TextView(this)
        t.text = text
        t.textSize = 14.5f
        t.setLineSpacing(0f, 1.25f)
        t.setTextColor(Color.parseColor("#455A64"))
        return t
    }

    private fun btn(text: String, color: String): Button {
        val b = Button(this)
        b.text = text
        b.isAllCaps = false
        b.setTextColor(Color.WHITE)
        b.textSize = 15f
        b.setTypeface(null, Typeface.BOLD)
        b.background = bg(Color.parseColor(color), 14)
        b.stateListAnimator = null
        return b
    }

    private fun isServiceOn(): Boolean {
        val enabled = Settings.Secure.getString(
            cont
