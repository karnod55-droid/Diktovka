package uz.karnod.diktovka

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent

class VolumeKeyService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private var down = false
    private var activated = false
    private val startLongPress = Runnable {
        if (down && !activated) {
            activated = true
            val intent = Intent(this, MainActivity::class.java).apply {
                action = MainActivity.ACTION_START
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            startActivity(intent)
        }
    }

    override fun onServiceConnected() {
        serviceInfo = serviceInfo.apply {
            flags = flags or android.accessibilityservice.AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() {
        handler.removeCallbacks(startLongPress)
        down = false
        activated = false
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode != KeyEvent.KEYCODE_VOLUME_DOWN) return false
        when (event.action) {
            KeyEvent.ACTION_DOWN -> {
                if (!down && event.repeatCount == 0) {
                    down = true
                    activated = false
                    handler.postDelayed(startLongPress, 700)
                }
                return activated
            }
            KeyEvent.ACTION_UP -> {
                handler.removeCallbacks(startLongPress)
                val wasActivated = activated
                down = false
                activated = false
                if (wasActivated) {
                    val intent = Intent(this, MainActivity::class.java).apply {\n                        action = MainActivity.ACTION_STOP\n                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)\n                    }\n                    startActivity(intent)
                    return true
                }
            }
        }
        return activated
    }
}
