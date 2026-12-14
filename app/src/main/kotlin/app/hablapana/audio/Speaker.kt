package app.hablapana.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import app.hablapana.core.Lang
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Sprachausgabe über die Android-Stimmen. [speak] wartet, bis der Text fertig gesprochen ist;
 * wird die aufrufende Coroutine abgebrochen, verstummt die Ausgabe.
 */
class Speaker(context: Context) : TextToSpeech.OnInitListener {
    private val tts = TextToSpeech(context.applicationContext, this)
    private val ready = CompletableDeferred<Boolean>()
    private val pending = ConcurrentHashMap<String, CompletableDeferred<Unit>>()
    @Volatile private var currentId: String? = null

    /** Sprechtempo, 1.0 = normal */
    @Volatile var rate: Float = 0.9f

    private var spanish: Locale? = null
    private val _spanishVoice = MutableStateFlow<String?>(null)
    /** Name der gefundenen spanischen Stimme, null = keine installiert */
    val spanishVoice: StateFlow<String?> = _spanishVoice

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) {
            ready.complete(false)
            return
        }
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) = finish(utteranceId)
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) = finish(utteranceId)
            override fun onError(utteranceId: String?, errorCode: Int) = finish(utteranceId)
            override fun onStop(utteranceId: String?, interrupted: Boolean) = finish(utteranceId)
        })
        // Lateinamerikanische Stimmen bevorzugen
        spanish = listOf("es-US", "es-MX", "es-419", "es-CO", "es")
            .map { Locale.forLanguageTag(it) }
            .firstOrNull { tts.isLanguageAvailable(it) >= TextToSpeech.LANG_AVAILABLE }
        _spanishVoice.value = spanish?.toLanguageTag()
        ready.complete(true)
    }

    private fun finish(id: String?) {
        if (id != null) pending.remove(id)?.complete(Unit)
    }

    suspend fun speak(text: String, lang: Lang, slow: Boolean = false, pitch: Float = 1f) {
        if (text.isBlank() || !ready.await()) return
        val locale = when (lang) {
            Lang.ES -> spanish ?: Locale.forLanguageTag("es")
            Lang.DE -> Locale.GERMANY
        }
        val id = UUID.randomUUID().toString()
        val done = CompletableDeferred<Unit>()
        pending[id] = done
        currentId = id
        tts.setLanguage(locale)
        tts.setSpeechRate(if (slow) rate * 0.65f else rate)
        tts.setPitch(pitch)
        if (tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, id) != TextToSpeech.SUCCESS) {
            pending.remove(id)
            return
        }
        try {
            done.await()
        } finally {
            if (!done.isCompleted) {
                pending.remove(id)
                // Nur stoppen, wenn nicht schon ein neuerer Text läuft
                if (currentId == id) tts.stop()
            }
        }
    }

    fun stop() {
        tts.stop()
    }
}
