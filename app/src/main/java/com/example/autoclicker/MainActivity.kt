package com.example.autoclicker

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("cfg", MODE_PRIVATE)
        val d = resources.displayMetrics.density
        val pad = (20 * d).toInt()

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(pad, pad, pad, pad)

        val info = TextView(this)
        info.textSize = 16f
        info.text = "১) নিচের বাটনে চেপে Accessibility-তে 'Auto Clicker' চালু করুন।\n" +
                "২) চালু হলে স্ক্রিনে লাল বৃত্ত আর Start প্যানেল আসবে।\n" +
                "৩) লাল বৃত্ত টেনে যেখানে ক্লিক চান সেখানে রাখুন।\n" +
                "৪) Start চাপুন। বন্ধ করতে Stop চাপুন।\n\n" +
                "সময় (মিলিসেকেন্ড, 1000 = ১ সেকেন্ড):"
        root.addView(info)

        val input = EditText(this)
        input.inputType = InputType.TYPE_CLASS_NUMBER
        input.setText(prefs.getLong("interval", 1000L).toString())
        root.addView(input)

        val group = RadioGroup(this)
        val single = RadioButton(this)
        single.text = "Single click"
        single.id = 1
        val dbl = RadioButton(this)
        dbl.text = "Double click"
        dbl.id = 2
        group.addView(single)
        group.addView(dbl)
        group.check(if (prefs.getBoolean("double", false)) 2 else 1)
        root.addView(group)

        val save = Button(this)
        save.text = "Save settings"
        save.setOnClickListener {
            val ms = input.text.toString().toLongOrNull() ?: 1000L
            prefs.edit()
                .putLong("interval", ms.coerceAtLeast(50L))
                .putBoolean("double", group.checkedRadioButtonId == 2)
                .apply()
            Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show()
        }
        root.addView(save)

        val open = Button(this)
        open.text = "Accessibility settings খুলুন"
        open.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        root.addView(open)

        val maker = TextView(this)
        maker.text = "Maker: Mamun"
        maker.textSize = 18f
        maker.setTypeface(null, Typeface.BOLD)
        maker.setPadding(0, (28 * d).toInt(), 0, 0)
        root.addView(maker)

        val about = TextView(this)
        about.text = "Ver. 1\nDate: 21 December 2026\nMJ Software"
        about.textSize = 15f
        about.setTypeface(null, Typeface.BOLD)
        about.setPadding(0, (8 * d).toInt(), 0, 0)
        root.addView(about)

        val scroll = ScrollView(this)
        scroll.addView(root)
        setContentView(scroll)
    }
}
