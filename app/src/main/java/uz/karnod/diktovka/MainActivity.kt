package uz.karnod.diktovka

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    companion object {
        const val ACTION_START = "uz.karnod.diktovka.START"
        const val ACTION_STOP = "uz.karnod.diktovka.STOP"
    }

    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showScreen()
        handleAction(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleAction(intent)
    }

    private fun handleAction(intent: Intent?) {
        when (intent?.action) {
            ACTION_START -> status.text = "Tugma bosib turilibdi. Ovoz yozish moduli hali ulanmagan."
            ACTION_STOP -> status.text = "Tugma qo‘yib yuborildi. Sinov yakunlandi."
        }
    }

    private fun showScreen() {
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
        val info = TextView(this).apply {
            text = "Ovoz pasaytirish tugmasini 1 soniya bosib turing. Qisqa bosish odatdagidek ishlashi kerak."
            textSize = 18f
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            text = "Holat: xizmatni yoqish kerak."
            textSize = 17f
            gravity = Gravity.CENTER
            contentDescription = text
        }
        val enable = Button(this).apply {
            text = "Tugma xizmatini yoqish"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        val about = TextView(this).apply {
            text = "Dasturchi: Karnod\nTelegram: t.me/karnod55"
            textSize = 16f
            gravity = Gravity.CENTER
        }
        layout.addView(title, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        layout.addView(info)
        layout.addView(status)
        layout.addView(enable)
        layout.addView(about)
        setContentView(layout)
    }
}
