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
        private const val REQ_AUDIO = 71
    }
    private lateinit var status: TextView
    private lateinit var resultText: TextView
    private var recognizer: SpeechRecognizer? = null
    private var language = "uz-UZ"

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
    private fun startDictation() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), REQ_AUDIO)
            status.text = "Mikrofon ruxsati so‘raldi. Ruxsat bergach tugmani qayta bosing."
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
                        if (!spoken.isNullOrBlank()) {
                            resultText.text = spoken
                            status.text = "Tayyor. Matn ekranda."
                        } else status.text = "Nutq aniqlanmadi."
                    }
                    override fun onPartialResults(partialResults: Bundle?) {
                        val spoken = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                        if (!spoken.isNullOrBlank()) resultText.text = spoken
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
        } catch (e: Exception) {
            status.text = "Ishga tushmadi: ${e.message ?: "noma’lum xato"}"
        }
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
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 32, 28, 32)
        }
        val title = TextView(this).apply { text = "Diktovka"; textSize = 30f; gravity = Gravity.CENTER }
        val info = TextView(this).apply {
            text = "Volume − tugmasini 1 soniya bosib turing. Qo‘yib yuborsangiz tinglash to‘xtaydi."
            textSize = 18f; gravity = Gravity.CENTER
        }
        status = TextView(this).apply { text = "Holat: tayyor"; textSize = 17f; gravity = Gravity.CENTER }
        resultText = TextView(this).apply { text = "Tanish natijasi shu yerda ko‘rinadi."; textSize = 20f; gravity = Gravity.CENTER; setPadding(0, 24, 0, 24) }
        val uz = Button(this).apply { text = "O‘zbekcha"; setOnClickListener { language = "uz-UZ"; status.text = "Til: o‘zbekcha" } }
        val ru = Button(this).apply { text = "Русский"; setOnClickListener { language = "ru-RU"; status.text = "Til: ruscha" } }
        val enable = Button(this).apply {
            text = "Tugma xizmatini yoqish"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        val about = TextView(this).apply { text = "Dasturchi: Karnod\nTelegram: t.me/karnod55"; textSize = 16f; gravity = Gravity.CENTER }
        listOf(title, info, status, resultText, uz, ru, enable, about).forEach {
            layout.addView(it, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        }
        setContentView(layout)
    }
    override fun onDestroy() {
        recognizer?.destroy()
        recognizer = null
        super.onDestroy()
    }
}
