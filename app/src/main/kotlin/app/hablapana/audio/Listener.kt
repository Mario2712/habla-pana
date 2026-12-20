package app.hablapana.audio

import app.hablapana.core.Language
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

sealed interface Heard {
    data class Text(val alternatives: List<String>) : Heard
    data class Failed(val message: String) : Heard
}

/** Einmalige Spracherkennung auf Spanisch über den Android-Dienst. Muss auf dem Main-Thread laufen. */
class Listener(private val context: Context) {
    fun isAvailable(): Boolean = SpeechRecognizer.isRecognitionAvailable(context)

    suspend fun listen(longForm: Boolean = false, onRms: (Float) -> Unit = {}, onReady: () -> Unit = {}): Heard = suspendCancellableCoroutine { cont ->
        val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
        val main = Handler(Looper.getMainLooper())
        var destroyed = false
        fun release(cancel: Boolean) = main.post {
            if (!destroyed) {
                destroyed = true
                if (cancel) recognizer.cancel()
                recognizer.destroy()
            }
        }
        fun done(result: Heard) {
            if (cont.isActive) cont.resume(result)
            release(cancel = false)
        }
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) = onReady()
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) = onRms(rmsdB)
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
            override fun onResults(results: Bundle?) {
                val list = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                done(if (list.isEmpty()) Heard.Failed("Nichts verstanden") else Heard.Text(list))
            }
            override fun onError(error: Int) = done(Heard.Failed(message(error)))
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Language.current.recognizerLocale)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
            if (longForm) {
                // Längere Pausen erlauben, damit mehrere Sätze am Stück gehen (nicht jedes Gerät beachtet das)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 2500L)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 2500L)
            }
        }
        recognizer.startListening(intent)
        cont.invokeOnCancellation { release(cancel = true) }
    }

    private fun message(error: Int) = when (error) {
        SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Nichts verstanden. Versuch es noch einmal."
        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Keine Internetverbindung für die Spracherkennung."
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Mikrofon-Berechtigung fehlt."
        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Spracherkennung ist gerade beschäftigt."
        SpeechRecognizer.ERROR_AUDIO -> "Problem mit dem Mikrofon."
        else -> "Spracherkennung fehlgeschlagen (Code $error)."
    }
}
