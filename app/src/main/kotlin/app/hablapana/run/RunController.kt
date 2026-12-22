package app.hablapana.run

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import app.hablapana.audio.Speaker
import app.hablapana.core.Cue
import app.hablapana.core.Lang
import app.hablapana.core.RunItem
import app.hablapana.core.RunPlan
import app.hablapana.data.ProgressRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Lauf-Modus: liest Sätze vor, lässt Zeit zum Antworten und spielt die Lösung.
 * Lebt in der Application, damit er bei gesperrtem Bildschirm weiterläuft (getragen vom RunService).
 */
class RunController(
    private val context: Context,
    private val speaker: Speaker,
    private val progress: ProgressRepository,
) {
    enum class Phase { INTRO, NARRATE, PROMPT, THINK, SOLUTION, REPEAT, DONE }

    data class State(
        val running: Boolean = false,
        val paused: Boolean = false,
        val title: String = "",
        val index: Int = 0,
        val total: Int = 0,
        /** Aktueller Übungssatz (bei Abfragen) */
        val item: RunItem? = null,
        /** Aktuell vorgelesener Text (bei Erklärungen, Dialogen, Ansagen) */
        val text: String? = null,
        val textLang: Lang = Lang.DE,
        val phase: Phase = Phase.INTRO,
    )

    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var job: Job? = null
    private var cues: List<Cue> = emptyList()
    private var pauseFactor = 1f
    private var repeat = true
    private var startedAt = 0L

    /** Spielt eine Folge von Bausteinen ab: ein Satztraining oder eine ganze Hörlektion. */
    fun start(title: String, cues: List<Cue>, pauseFactor: Float, repeat: Boolean) {
        if (cues.isEmpty()) return
        this.cues = cues
        this.pauseFactor = pauseFactor
        this.repeat = repeat
        startedAt = System.currentTimeMillis()
        _state.value = State(running = true, title = title, total = cues.size)
        ContextCompat.startForegroundService(context, Intent(context, RunService::class.java))
        play(0)
    }

    private fun play(from: Int) {
        job?.cancel()
        _state.update { it.copy(paused = false) }
        job = scope.launch {
            for (i in from until cues.size) {
                when (val cue = cues[i]) {
                    is Cue.Say -> {
                        _state.update { it.copy(index = i, item = null, text = cue.text, textLang = cue.lang, phase = Phase.NARRATE) }
                        speaker.speak(cue.text, cue.lang, pitch = cue.pitch, region = cue.region)
                        delay(250)
                    }
                    is Cue.Pause -> {
                        _state.update { it.copy(index = i, phase = if (it.phase == Phase.NARRATE) Phase.THINK else it.phase) }
                        delay((cue.millis * pauseFactor).toLong())
                    }
                    is Cue.Prompt -> {
                        val item = cue.item
                        _state.update { it.copy(index = i, item = item, text = null, phase = Phase.PROMPT) }
                        if (item.say.isEmpty()) speaker.speak(item.de, Lang.DE)
                        else item.say.forEach { speaker.speak(it.text, it.lang, region = it.region) }
                        item.from?.let { speaker.speak(it, Lang.ES) }
                        _state.update { it.copy(phase = Phase.THINK) }
                        delay(RunPlan.pauseMillis(item.es, pauseFactor))
                        _state.update { it.copy(phase = Phase.SOLUTION) }
                        speaker.speak(item.es, Lang.ES)
                        if (repeat) {
                            delay(900)
                            speaker.speak(item.es, Lang.ES)
                        }
                        _state.update { it.copy(phase = Phase.REPEAT) }
                        delay(RunPlan.pauseMillis(item.es, pauseFactor * 0.7f))
                    }
                }
            }
            _state.update { it.copy(phase = Phase.DONE, item = null, text = null) }
            stop()
        }
    }

    fun pause() {
        if (!_state.value.running || _state.value.paused) return
        job?.cancel()
        speaker.stop()
        _state.update { it.copy(paused = true) }
    }

    fun resume() {
        val s = _state.value
        if (s.running && s.paused) play(s.index)
    }

    fun togglePause() = if (_state.value.paused) resume() else pause()

    /** Weiter zum nächsten Baustein (Pausen werden übersprungen). */
    fun next() {
        val s = _state.value
        if (!s.running) return
        var i = (s.index + 1).coerceAtMost(cues.lastIndex)
        while (i < cues.lastIndex && cues[i] is Cue.Pause) i++
        play(i)
    }

    /** Den aktuellen Satz nochmal (bei einer Pause: das davor). */
    fun again() {
        val s = _state.value
        if (!s.running) return
        var i = s.index
        while (i > 0 && cues[i] is Cue.Pause) i--
        play(i)
    }

    fun stop() {
        job?.cancel()
        speaker.stop()
        if (_state.value.running) {
            val seconds = (System.currentTimeMillis() - startedAt) / 1000
            progress.update { it.withStudyTime(ProgressRepository.today(), seconds) }
        }
        _state.value = State()
    }
}
