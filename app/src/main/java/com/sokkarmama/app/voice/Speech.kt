package com.sokkarmama.app.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.sokkarmama.app.data.Foods
import com.sokkarmama.app.data.Store
import java.util.Locale

/**
 * Speech-to-text engine. Today it uses Android's built-in recogniser with Moroccan Arabic (ar-MA).
 * Cloud engines (Gemini, Whisper, a Darija-tuned model…) can be added behind the same API and
 * compared in the onboarding voice test.
 */
class DarijaRecognizer(context: Context) {
    val partial = mutableStateOf("")
    val results = mutableStateOf<List<String>?>(null)
    val error = mutableStateOf<Int?>(null)
    val listening = mutableStateOf(false)
    val level = mutableStateOf(0f)

    private val recognizer: SpeechRecognizer? =
        if (SpeechRecognizer.isRecognitionAvailable(context)) SpeechRecognizer.createSpeechRecognizer(context) else null

    val available: Boolean get() = recognizer != null

    init {
        recognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { listening.value = true }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) { level.value = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f) }
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { listening.value = false }
            override fun onError(code: Int) {
                listening.value = false
                error.value = code
            }
            override fun onResults(bundle: Bundle?) {
                listening.value = false
                results.value = bundle?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.toList() ?: emptyList()
            }
            override fun onPartialResults(bundle: Bundle?) {
                bundle?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.let { partial.value = it }
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
    }

    fun start() {
        partial.value = ""
        results.value = null
        error.value = null
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-MA")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ar-MA")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
        }
        recognizer?.startListening(intent)
    }

    fun stop() { recognizer?.stopListening() }

    fun destroy() { recognizer?.destroy() }
}

@Composable
fun rememberRecognizer(): DarijaRecognizer {
    val context = LocalContext.current
    val recognizer = remember { DarijaRecognizer(context) }
    DisposableEffect(Unit) { onDispose { recognizer.destroy() } }
    return recognizer
}

/** Word accuracy (0–100) of what was heard against the expected phrase, using word edit distance. */
fun wordAccuracy(expected: String, heard: List<String>): Int {
    val exp = Foods.normalize(expected).split(" ").filter { it.isNotBlank() }
    if (exp.isEmpty()) return 0
    var best = 0
    for (h in heard) {
        val got = Foods.normalize(h).split(" ").filter { it.isNotBlank() }
        val d = Array(exp.size + 1) { IntArray(got.size + 1) }
        for (i in 0..exp.size) d[i][0] = i
        for (j in 0..got.size) d[0][j] = j
        for (i in 1..exp.size) for (j in 1..got.size) {
            val cost = if (exp[i - 1] == got[j - 1]) 0 else 1
            d[i][j] = minOf(d[i - 1][j] + 1, d[i][j - 1] + 1, d[i - 1][j - 1] + cost)
        }
        val score = ((1f - d[exp.size][got.size].toFloat() / exp.size) * 100).toInt().coerceIn(0, 100)
        if (score > best) best = score
    }
    return best
}

/** Text-to-speech in Arabic, so every answer can be heard. */
object Speaker {
    private var tts: TextToSpeech? = null
    private var ready = false

    fun init(context: Context) {
        if (tts != null) return
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val t = tts ?: return@TextToSpeech
                val moroccan = Locale("ar", "MA")
                val result = t.setLanguage(moroccan)
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    t.setLanguage(Locale("ar"))
                }
                ready = true
            }
        }
    }

    fun speak(text: String) {
        val t = tts ?: return
        if (!ready) return
        t.setSpeechRate(Store.data.value.speechRate)
        t.speak(text, TextToSpeech.QUEUE_FLUSH, null, "sokkar")
    }

    fun stop() { tts?.stop() }
}
