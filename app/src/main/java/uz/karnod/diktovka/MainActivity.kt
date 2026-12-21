package uz.karnod.diktovka

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 32, 28, 32)
            contentDescription = "Diktovka dasturining asosiy oynasi"
        }
        val title = TextView(this).apply {
            text = "Diktovka"
            textSize = 30f
            gravity = Gravity.CENTER
        }
        val status = TextView(this).apply {
            text = "Oflayn nutqni tanish moduli ulanmoqda."
            textSize = 18f
            gravity = Gravity.CENTER
            contentDescription = text
        }
        val info = TextView(this).apply {
            text = "O‘zbekcha va ruscha diktovka"
            textSize = 16f
            gravity = Gravity.CENTER
        }
        val about = Button(this).apply {
            text = "Dasturchi haqida"
            setOnClickListener { status.text = "Dasturchi: Karnod. Telegram: t.me/karnod55" }
        }
        layout.addView(title, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        layout.addView(info)
        layout.addView(status)
        layout.addView(about)
        setContentView(layout)
    }
}
