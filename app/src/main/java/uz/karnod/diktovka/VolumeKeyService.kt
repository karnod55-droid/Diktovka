package uz.karnod.diktovka

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent

class VolumeKeyService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private var tapCount = 0
    private var pressed = false
    private var dictationActive = false
    private var lastKey = -1
    private val finishTaps = Runnable {
        val expected = getSharedPreferences(MainActivity.PREFS, MODE_PRIVATE).getInt(MainActivity.PREF_TAPS, 2)
        if (tapCount == expected) {
            dictationActive = !dictationActive
            val intent = Intent(this, MainActivity::class.java).apply {
                action = if (dictationActive) MainActivity.ACTION_START else MainActivity.ACTION_STOP
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            startActivity(intent)
        }
        tapCount = 0
        lastKey = -1
    }

    override fun onServiceConnected() {
        serviceInfo = serviceInfo.apply {
            flags = flags or android.accessibilityservice.AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS
        }
    }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() {
        handler.removeCallbacks(finishTaps)
        tapCount = 0
        pressed = false
        lastKey = -1
    }
    override fun onKeyEvent(event: KeyEvent): Boolean {
        val selectedKey = getSharedPreferences(MainActivity.PREFS, MODE_PRIVATE).getInt(MainActivity.PREF_KEY, KeyEvent.KEYCODE_VOLUME_DOWN)
        if (event.keyCode != selectedKey) return false
        when (event.action) {
            KeyEvent.ACTION_DOWN -> {
                if (!pressed && event.repeatCount == 0) {
                    pressed = true
                    if (lastKey != -1 && lastKey != event.keyCode) tapCount = 0
                    lastKey = event.keyCode
                }
                return true
            }
            KeyEvent.ACTION_UP -> {
                if (pressed) {
                    pressed = false
                    tapCount++
                    handler.removeCallbacks(finishTaps)
                    handler.postDelayed(finishTaps, 600)
                }
                return true
            }
        }
        return true
    }
}
