package com.example.autoclicker

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.view.Gravity
import android.view.animation.DecelerateInterpolator
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var ui: Ui
    private lateinit var statusView: TextView
    private lateinit var statusBox: LinearLayout

    private fun isServiceOn(): Boolean {
        val enabled = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabled.contains(packageName) && enabled.contains("ClickService")
    }

    private fun refreshStatus() {
        if (isServiceOn()) {
            statusView.text = "✅  সার্ভিস চালু আছে\nলাল বৃত্ত আর Start প্যানেল স্ক্রিনে আছে"
            statusBox.background = ui.bg(Color.parseColor("#2E7D32"), 22)
        } else {
            statusView.text = "⚠️  সার্ভিস বন্ধ আছে\nনিচের বাটনে চেপে চালু করুন"
            statusBox.background = ui.bg(Color.parseColor("#C62828"), 22)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        ui = Ui(this)
        val prefs = getSharedPreferences("cfg", MODE_PRIVATE)

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL

        // হেডার
        val header = LinearLayout(this)
        header.orientation = LinearLayout.VERTICAL
        header.gravity = Gravity.CENTER_HORIZONTAL
        header.setPadding(ui.dp(20), ui.dp(44), ui.dp(20), ui.dp(40))
        val hbg = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(Color.parseColor("#1A237E"), Color.parseColor("#7E57C2"))
        )
        val r = ui.dp(32).toFloat()
        hbg.cornerRadii = floatArrayOf(0f, 0f, 0f, 0f, r, r, r, r)
        header.background = hbg

        val appName = TextView(this)
        appName.text = "Auto Clicker"
        appName.textSize = 28f
        appName.setTypeface(null, Typeface.BOLD)
        appName.setTextColor(Color.WHITE)
        appName.gravity = Gravity.CENTER
        header.addView(appName)

        val tag = TextView(this)
        tag.text = "স্মার্ট ও সহজ অটো ট্যাপ"
        tag.textSize = 14f
        tag.setTextColor(Color.parseColor("#D1C4E9"))
        tag.gravity = Gravity.CENTER
        header.addView(tag)
        root.addView(header)

        val content = LinearLayout(this)
        content.orientation = LinearLayout.VERTICAL
        content.setPadding(ui.dp(16), ui.dp(18), ui.dp(16), ui.dp(24))
        root.addView(content)

        // স্ট্যাটাস
        statusBox = LinearLayout(this)
        statusBox.orientation = LinearLayout.VERTICAL
        statusBox.setPadding(ui.dp(18), ui.dp(16), ui.dp(18), ui.dp(16))
        statusBox.layoutParams = ui.lp(0, 14)
        statusBox.elevation = ui.dp(3).toFloat()
        statusView = TextView(this)
        statusView.textSize = 15.5f
        statusView.setLineSpacing(0f, 1.2f)
        statusView.setTypeface(null, Typeface.BOLD)
        statusView.setTextColor(Color.WHITE)
        statusBox.addView(statusView)
        val openBtn = ui.btn("⚙️  Accessibility সেটিংস খুলুন", "#1565C0")
        openBtn.layoutParams = ui.lp(12, 0)
        openBtn.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        statusBox.addView(openBtn)
        content.addView(statusBox)

        // কীভাবে চালাবেন
        val howCard = ui.card()
        howCard.addView(ui.title("📘  কীভাবে চালাবেন"))
        howCard.addView(
            ui.body(
                "১) ওপরের বাটনে সার্ভিস চালু করুন।\n" +
                        "২) স্ক্রিনে লাল বৃত্ত আর Start প্যানেল আসবে।\n" +
                        "৩) ☰ ধরে প্যানেল সরান, লাল বৃত্ত টেনে ক্লিকের জায়গায় রাখুন।\n" +
                        "৪) Start চাপুন, বন্ধ করতে Stop চাপুন।"
            )
        )
        content.addView(howCard)

        // গতি
        val timeCard = ui.card()
        timeCard.addView(ui.title("⏱️  ক্লিকের গতি"))
        val input = EditText(this)
        input.inputType = InputType.TYPE_CLASS_NUMBER
        input.hint = "মিলিসেকেন্ড (1000 = ১ সেকেন্ড)"
        input.textSize = 16f
        input.background = ui.bg(Color.parseColor("#F1F3F9"), 14)
        input.setPadding(ui.dp(14), ui.dp(12), ui.dp(14), ui.dp(12))
        input.setText(prefs.getLong("interval", 1000L).toString())
        timeCard.addView(input)

        val presets = LinearLayout(this)
        presets.orientation = LinearLayout.HORIZONTAL
        val names = listOf("Fast" to 200L, "Normal" to 1000L, "Slow" to 3000L)
        val chips = mutableListOf<Pair<Button, Long>>()
        fun highlight() {
            val cur = input.text.toString().toLongOrNull()
            for ((b, v) in chips) {
                val c = if (cur == v) "#5E35B1" else "#B39DDB"
                b.background = ui.bg(Color.parseColor(c), 16)
            }
        }
        for ((name, ms) in names) {
            val b = ui.btn(name + "\n" + ms + "ms", "#B39DDB")
            val p = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            p.setMargins(ui.dp(3), ui.dp(12), ui.dp(3), 0)
            b.layoutParams = p
            b.setOnClickListener {
                input.setText(ms.toString())
                highlight()
            }
            chips.add(Pair(b, ms))
            presets.addView(b)
        }
        timeCard.addView(presets)
        highlight()
        content.addView(timeCard)

        // ক্লিকের ধরন
        val typeCard = ui.card()
        typeCard.addView(ui.title("🖱️  ক্লিকের ধরন"))
        val group = RadioGroup(this)
        group.orientation = RadioGroup.HORIZONTAL
        val single = RadioButton(this)
        single.text = "Single click   "
        single.id = 1
        val dbl = RadioButton(this)
        dbl.text = "Double click"
        dbl.id = 2
        group.addView(single)
        group.addView(dbl)
        group.check(if (prefs.getBoolean("double", false)) 2 else 1)
        typeCard.addView(group)

        val save = ui.btn("💾  সেভ করুন", "#2E7D32")
        save.layoutParams = ui.lp(14, 0)
        save.setOnClickListener {
            val ms = input.text.toString().toLongOrNull() ?: 1000L
            val safe = ms.coerceAtLeast(50L)
            prefs.edit()
                .putLong("interval", safe)
                .putBoolean("double", group.checkedRadioButtonId == 2)
                .apply()
            input.setText(safe.toString())
            highlight()
            Toast.makeText(this, "সেভ হয়েছে ✔", Toast.LENGTH_SHORT).show()
        }
        typeCard.addView(save)
        content.addView(typeCard)

        // ফুটার
        val footer = LinearLayout(this)
        footer.orientation = LinearLayout.VERTICAL
        footer.gravity = Gravity.CENTER_HORIZONTAL
        footer.setPadding(0, ui.dp(10), 0, ui.dp(6))

        val maker = TextView(this)
        maker.text = "Maker : Mamun"
        maker.textSize = 13f
        maker.setTypeface(null, Typeface.ITALIC)
        maker.setTextColor(Color.parseColor("#90A4AE"))
        maker.gravity = Gravity.CENTER
        footer.addView(maker)

        val about = TextView(this)
        about.text = "Ver. 1  •  21 December 2026  •  MJ Software"
        about.textSize = 11.5f
        about.setTextColor(Color.parseColor("#B0BEC5"))
        about.gravity = Gravity.CENTER
        about.setPadding(0, ui.dp(4), 0, 0)
        footer.addView(about)
        content.addView(footer)

        val scroll = ScrollView(this)
        scroll.setBackgroundColor(Color.parseColor("#ECEFF1"))
        scroll.addView(root)

        // আইফোনের মতো ওপেন স্ক্রিন
        val splash = LinearLayout(this)
        splash.orientation = LinearLayout.VERTICAL
        splash.gravity = Gravity.CENTER
        splash.background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(Color.parseColor("#1A237E"), Color.parseColor("#7E57C2"))
        )

        val icon = TextView(this)
        icon.text = "👆"
        icon.textSize = 46f
        icon.gravity = Gravity.CENTER
        icon.background = ui.bg(Color.parseColor("#33FFFFFF"), 28)
        icon.layoutParams = LinearLayout.LayoutParams(ui.dp(104), ui.dp(104))
        splash.addView(icon)

        val sName = TextView(this)
        sName.text = "Auto Clicker"
        sName.textSize = 22f
        sName.setTypeface(null, Typeface.BOLD)
        sName.setTextColor(Color.WHITE)
        sName.gravity = Gravity.CENTER
        sName.setPadding(0, ui.dp(18), 0, 0)
        splash.addView(sName)

        val sMaker = TextView(this)
        sMaker.text = "Maker : Mamun  •  MJ Software"
        sMaker.textSize = 12f
        sMaker.setTextColor(Color.parseColor("#D1C4E9"))
        sMaker.gravity = Gravity.CENTER
        sMaker.setPadding(0, ui.dp(6), 0, 0)
        splash.addView(sMaker)

        val frame = FrameLayout(this)
        frame.addView(scroll)
        frame.addView(splash)
        setContentView(frame)

        scroll.alpha = 0f
        scroll.scaleX = 0.94f
        scroll.scaleY = 0.94f
        icon.alpha = 0f
        icon.scaleX = 0.5f
        icon.scaleY = 0.5f
        icon.animate().alpha(1f).scaleX(1f).scaleY(1f)
            .setDuration(550).setInterpolator(DecelerateInterpolator()).start()

        splash.postDelayed({
            scroll.animate().alpha(1f).scaleX(1f).scaleY(1f)
                .setDuration(450).setInterpolator(DecelerateInterpolator()).start()
            splash.animate().alpha(0f).scaleX(1.5f).scaleY(1.5f)
                .setDuration(450).setInterpolator(DecelerateInterpolator())
                .withEndAction { frame.removeView(splash) }.start()
        }, 1000)

        refreshStatus()
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
    }
}
