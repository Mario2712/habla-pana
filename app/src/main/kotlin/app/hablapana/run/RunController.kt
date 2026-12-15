package app.hablapana.run

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import app.hablapana.audio.Speaker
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
    enum class Phase { INTRO, PROMPT, THINK, SOLUTION, REPEAT, DONE }

    data class State(
        val running: Boolean = false,
        val paused: Boolean = false,
        val title: String = "",
        val index: Int = 0,
        val total: Int = 0,
        val item: RunItem? = null,
        val phase: Phase = Phase.INTRO,
    )

    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var job: Job? = null
    private var items: List<RunItem> = emptyList()
    private var pauseFactor = 1f
    private var repeat = true
    private var startedAt = 0L

    fun start(title: String, items: List<RunItem>, pauseFactor: Float, repeat: Boolean) {
        if (items.isEmpty()) return
        this.items = items
        this.pauseFactor = pauseFactor
        this.repeat = repeat
        startedAt = System.currentTimeMillis()
        _state.value = State(running = true, title = title, total = items.size, item = items.first())
        ContextCompat.startForegroundService(context, Intent(context, RunService::class.java))
        play(0, withIntro = true)
    }

    private fun play(from: Int, withIntro: Boolean = false) {
        job?.cancel()
        _state.update { it.copy(paused = false) }
        job = scope.launch {
            if (withIntro) {
                _state.update { it.copy(phase = Phase.INTRO) }
                speaker.speak("Lauf-Modus. Hör den deutschen Satz und sag ihn laut auf Spanisch. Los geht's!", Lang.DE)
                delay(800)
            }
            for (i in from until items.size) {
                val item = items[i]
                _state.update { it.copy(index = i, item = item, phase = Phase.PROMPT) }
                speaker.speak(item.de, Lang.DE)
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
            _state.update { it.copy(phase = Phase.DONE) }
            speaker.speak("¡Muy bien! Geschafft. Bis zum nächsten Lauf!", Lang.DE)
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

    /** Weiter zum nächsten Satz. */
    fun next() {
        val s = _state.value
        if (s.running) play((s.index + 1).coerceAtMost(items.lastIndex))
    }

    /** Den aktuellen Satz nochmal. */
    fun again() {
        val s = _state.value
        if (s.running) play(s.index)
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
