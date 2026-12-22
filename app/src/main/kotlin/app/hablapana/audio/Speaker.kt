package app.hablapana.audio

import app.hablapana.core.Language
import android.content.Context
import android.media.AudioAttributes
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import app.hablapana.core.Lang
import app.hablapana.core.Settings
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

    /** Sprechtempo Spanisch, 1.0 = normal */
    @Volatile var rate: Float = 0.9f
    /** Sprechtempo Deutsch */
    @Volatile var germanRate: Float = 1.0f
    @Volatile private var germanVoiceName: String? = null
    @Volatile private var spanishVoiceName: String? = null
    private var voicesByName: Map<String, Voice> = emptyMap()

    private val _voices = MutableStateFlow<Map<Lang, List<VoiceOption>>>(emptyMap())
    /** Installierte Stimmen je Sprache, zur Auswahl in den Einstellungen */
    val voices: StateFlow<Map<Lang, List<VoiceOption>>> = _voices

    fun apply(settings: Settings) {
        rate = settings.speechRate
        germanRate = settings.germanRate
        germanVoiceName = settings.germanVoice
        spanishVoiceName = settings.spanishVoice
    }

    private var spanish: Locale? = null
    private val _spanishVoice = MutableStateFlow<String?>(null)
    /** Name der gefundenen spanischen Stimme, null = keine installiert */
    val spanishVoice: StateFlow<String?> = _spanishVoice

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) {
            ready.complete(false)
            return
        }
        // Über den Medien-Kanal ausgeben: Lautstärketasten und Kopfhörer wie bei Musik
        tts.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build(),
        )
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) = finish(utteranceId)
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) = finish(utteranceId)
            override fun onError(utteranceId: String?, errorCode: Int) = finish(utteranceId)
            override fun onStop(utteranceId: String?, interrupted: Boolean) = finish(utteranceId)
        })
        // Bevorzugte Stimmen der Zielsprache (Sprachpaket)
        spanish = Language.current.voiceLocales
            .map { Locale.forLanguageTag(it) }
            .firstOrNull { tts.isLanguageAvailable(it) >= TextToSpeech.LANG_AVAILABLE }
        _spanishVoice.value = spanish?.toLanguageTag()
        loadVoices()
        ready.complete(true)
    }

    private fun loadVoices() {
        val all = runCatching { tts.voices.orEmpty() }.getOrDefault(emptySet())
            .filter { TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED !in it.features }
        voicesByName = all.associateBy { it.name }
        fun options(lang: String, preferred: List<String>) = all
            .filter { it.locale.language == lang }
            .sortedWith(
                compareBy<Voice>(
                    { preferred.indexOf(it.locale.country).let { i -> if (i < 0) preferred.size else i } },
                    { it.isNetworkConnectionRequired },
                    { it.name },
                ),
            )
            .groupBy { it.locale.country }
            .flatMap { (_, list) ->
                list.mapIndexed { i, v ->
                    val where = v.locale.getDisplayCountry(Locale.GERMAN).ifBlank { v.locale.country }
                    val online = if (v.isNetworkConnectionRequired) " (online)" else ""
                    VoiceOption(v.name, "$where · Stimme ${i + 1}$online")
                }
            }
        _voices.value = mapOf(
            Lang.DE to options("de", listOf("DE", "AT", "CH")),
            Lang.ES to options(Language.current.voiceLanguage, Language.current.voiceCountries),
        )
    }

    private fun finish(id: String?) {
        if (id != null) pending.remove(id)?.complete(Unit)
    }

    /** @param speed festes Tempo statt der Einstellung, z. B. 1.0 für Geschichten in normalem Tempo */
    /** @param region Stimme einer Region der Zielsprache (z. B. "ES" für Spanien), sofern installiert; sonst die normale Stimme */
    suspend fun speak(text: String, lang: Lang, slow: Boolean = false, pitch: Float = 1f, speed: Float? = null, region: String? = null) {
        if (text.isBlank() || !ready.await()) return
        val regional = region?.takeIf { lang == Lang.ES }?.let(::regionalLocale)
        val locale = when (lang) {
            Lang.ES -> regional ?: spanish ?: Locale.forLanguageTag(Language.current.voiceLanguage)
            Lang.DE -> Locale.GERMANY
        }
        val id = UUID.randomUUID().toString()
        val done = CompletableDeferred<Unit>()
        pending[id] = done
        currentId = id
        val chosen = when (lang) {
            Lang.DE -> germanVoiceName
            Lang.ES -> spanishVoiceName
        }?.let { voicesByName[it] }
        val regionalVoice = regional?.let { r ->
            voicesByName.values.filter { it.locale.language == r.language && it.locale.country == r.country }
                .sortedBy { it.isNetworkConnectionRequired }.firstOrNull()
        }
        when {
            regionalVoice != null -> tts.setVoice(regionalVoice)
            regional != null -> tts.setLanguage(regional)
            chosen != null -> tts.setVoice(chosen)
            else -> tts.setLanguage(locale)
        }
        val base = if (lang == Lang.DE) germanRate else rate
        tts.setSpeechRate(speed ?: if (slow) base * 0.65f else base)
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

    private val regionalCache = mutableMapOf<String, Locale?>()

    /** Erste installierte Stimme für die Region, oder null */
    private fun regionalLocale(region: String): Locale? = regionalCache.getOrPut(region) {
        Language.current.regionalVoices[region].orEmpty().map { Locale.forLanguageTag(it) }
            .firstOrNull { tts.isLanguageAvailable(it) >= TextToSpeech.LANG_COUNTRY_AVAILABLE }
    }

    fun stop() {
        tts.stop()
    }
}

data class VoiceOption(val name: String, val label: String)
