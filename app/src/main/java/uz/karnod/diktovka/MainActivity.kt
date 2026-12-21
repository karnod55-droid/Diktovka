package uz.karnod.diktovka

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    companion object {
        const val ACTION_START = "uz.karnod.diktovka.START"
        const val ACTION_STOP = "uz.karnod.diktovka.STOP"
        const val PREFS = "diktovka_settings"
        const val PREF_KEY = "trigger_key"
        const val PREF_TAPS = "trigger_taps"
        private const val REQ_AUDIO = 71
    }
    private lateinit var status: TextView
    private lateinit var resultText: TextView
    private var recognizer: SpeechRecognizer? = null
    private var language = "uz-UZ"
    private var script = "latin"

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
            ACTION_START -> startDictation()
            ACTION_STOP -> stopDictation()
        }
    }
    private fun renderText(value: String) {
        resultText.text = if (script == "cyrillic" && language == "uz-UZ") toCyrillic(value) else value
    }
    private fun toCyrillic(input: String): String {
        val pairs = listOf(
            "o‘" to "ў", "oʻ" to "ў", "g‘" to "ғ", "gʻ" to "ғ",
            "sh" to "ш", "ch" to "ч", "yo" to "ё", "yu" to "ю", "ya" to "я",
            "a" to "а", "b" to "б", "d" to "д", "e" to "е", "f" to "ф",
            "g" to "г", "h" to "ҳ", "i" to "и", "j" to "ж", "k" to "к",
            "l" to "л", "m" to "м", "n" to "н", "o" to "о", "p" to "п",
            "q" to "қ", "r" to "р", "s" to "с", "t" to "т", "u" to "у",
            "v" to "в", "x" to "х", "y" to "й", "z" to "з"
        )
        val out = StringBuilder()
        var i = 0
        while (i < input.length) {
            val remaining = input.substring(i)
            val match = pairs.firstOrNull { remaining.startsWith(it.first, ignoreCase = true) }
            if (match != null) {
                val original = input.substring(i, i + match.first.length)
                val converted = if (original.first().isUpperCase()) match.second.replaceFirstChar { it.uppercase() } else match.second
                out.append(converted); i += match.first.length
            } else { out.append(input[i]); i++ }
        }
        return out.toString()
    }
    private fun startDictation() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), REQ_AUDIO)
            status.text = "Mikrofon ruxsati so‘raldi. Ruxsat bergach qayta urinib ko‘ring."
            return
        }
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            status.text = "Bu telefonda nutqni tanish xizmati topilmadi."
            return
        }
        try {
            recognizer?.destroy()
            recognizer = SpeechRecognizer.createSpeechRecognizer(this).also { sr ->
                sr.setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) { status.text = "Tinglayapman..." }
                    override fun onBeginningOfSpeech() { status.text = "Gapiring..." }
                    override fun onRmsChanged(rmsdB: Float) = Unit
                    override fun onBufferReceived(buffer: ByteArray?) = Unit
                    override fun onEndOfSpeech() { status.text = "Nutq qayta ishlanmoqda..." }
                    override fun onError(error: Int) { status.text = "Nutqni tanishda xatolik: $error." }
                    override fun onResults(results: Bundle?) {
                        val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                        if (!spoken.isNullOrBlank()) { renderText(spoken); status.text = "Tayyor. Matn ekranda." }
                        else status.text = "Nutq aniqlanmadi."
                    }
                    override fun onPartialResults(partialResults: Bundle?) {
                        val spoken = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                        if (!spoken.isNullOrBlank()) renderText(spoken)
                    }
                    override fun onEvent(eventType: Int, params: Bundle?) = Unit
                })
            }
            val request = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, language)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, language)
                putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            }
            status.text = "Mikrofon ishga tushmoqda..."
            recognizer?.startListening(request)
        } catch (e: Exception) { status.text = "Ishga tushmadi: ${e.message ?: "noma’lum xato"}" }
    }
    private fun stopDictation() {
        try { recognizer?.stopListening() } catch (_: Exception) { }
        status.text = "Tinglash to‘xtatildi."
    }
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQ_AUDIO && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) startDictation()
        else if (requestCode == REQ_AUDIO) status.text = "Mikrofon ruxsati berilmadi."
    }
    private fun showScreen() {
        val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setPadding(24, 24, 24, 24) }
        fun label(value: String, size: Float = 17f) = TextView(this).apply { text = value; textSize = size; gravity = Gravity.CENTER; setPadding(0, 8, 0, 8) }
        val title = label("Diktovka", 28f)
        val info = label("Tanlangan ovoz tugmasini belgilangan marta tez bosing: diktovka boshlanadi. Yana shu tarzda bossangiz to‘xtaydi.")
        status = label("Holat: tayyor")
        resultText = label("Tanish natijasi shu yerda ko‘rinadi.", 20f)
        val settingsTitle = label("SOZLAMALAR", 20f)
        val keyInfo = label("Boshqaruv tugmasi: ${if (prefs.getInt(PREF_KEY, 25) == 24) "Volume +" else "Volume −"}")
        val keyRow = LinearLayout(this).apply { gravity = Gravity.CENTER }
        keyRow.addView(Button(this).apply { text = "Volume +"; setOnClickListener { prefs.edit().putInt(PREF_KEY, 24).apply(); keyInfo.text = "Boshqaruv tugmasi: Volume +" } })
        keyRow.addView(Button(this).apply { text = "Volume −"; setOnClickListener { prefs.edit().putInt(PREF_KEY, 25).apply(); keyInfo.text = "Boshqaruv tugmasi: Volume −" } })
        val tapInfo = label("Bosish soni: ${prefs.getInt(PREF_TAPS, 2)}")
        val tapRow = LinearLayout(this).apply { gravity = Gravity.CENTER }
        listOf(2, 3, 4).forEach { n -> tapRow.addView(Button(this).apply { text = "${n} marta"; setOnClickListener { prefs.edit().putInt(PREF_TAPS, n).apply(); tapInfo.text = "Bosish soni: $n" } }) }
        val langInfo = label("Nutq tili")
        val langRow = LinearLayout(this).apply { gravity = Gravity.CENTER }
        langRow.addView(Button(this).apply { text = "O‘zbek lotin"; setOnClickListener { language = "uz-UZ"; script = "latin"; status.text = "Til: o‘zbek lotin" } })
        langRow.addView(Button(this).apply { text = "Ўзбек кирилл"; setOnClickListener { language = "uz-UZ"; script = "cyrillic"; status.text = "Til: o‘zбек кирилл" } })
        langRow.addView(Button(this).apply { text = "Русский"; setOnClickListener { language = "ru-RU"; script = "latin"; status.text = "Til: русский" } })
        val enable = Button(this).apply { text = "Tugma xizmatini yoqish"; setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) } }
        val about = label("Dasturchi: Karnod\nTelegram: t.me/karnod55")
        listOf(title, info, status, resultText, settingsTitle, keyInfo, keyRow, tapInfo, tapRow, langInfo, langRow, enable, about).forEach {
            layout.addView(it, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        }
        setContentView(layout)
    }
    override fun onDestroy() { recognizer?.destroy(); recognizer = null; super.onDestroy() }
}
