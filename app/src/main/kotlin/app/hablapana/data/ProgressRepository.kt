package app.hablapana.data

import android.content.Context
import android.util.Log
import app.hablapana.core.Content
import app.hablapana.core.Progress
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicReference
import java.time.LocalDate

/** Hält den Lernstand und speichert ihn bei jeder Änderung als JSON-Datei. */
class ProgressRepository(context: Context) {
    private val file = File(context.filesDir, "progress.json")
    private val _state = MutableStateFlow(load())
    val state: StateFlow<Progress> = _state.asStateFlow()

    fun update(change: (Progress) -> Progress) {
        val next = change(_state.value)
        if (next == _state.value) return
        _state.value = next
        // Speichern im Hintergrund; bei schnellen Änderungen wird nur der neueste Stand geschrieben
        if (pending.getAndSet(next) == null) writer.execute { pending.getAndSet(null)?.let(::save) }
    }

    /** Ersetzt den ganzen Lernstand (Wiederherstellen einer Sicherung) und speichert sofort. */
    fun replace(p: Progress) {
        _state.value = p
        writer.execute { save(p) }
    }

    private val pending = AtomicReference<Progress?>(null)
    private val writer = Executors.newSingleThreadExecutor { Thread(it, "habla-save") }

    private fun load(): Progress = runCatching {
        if (file.exists()) Content.json.decodeFromString(Progress.serializer(), file.readText()) else Progress()
    }.getOrElse {
        Log.e("HablaPana", "Fortschritt konnte nicht gelesen werden", it)
        file.copyTo(File(file.parentFile, "progress-defekt.json"), overwrite = true)
        Progress()
    }

    private fun save(p: Progress) {
        val tmp = File(file.parentFile, "progress.json.tmp")
        tmp.writeText(Content.json.encodeToString(Progress.serializer(), p))
        if (!tmp.renameTo(file)) {
            file.delete()
            tmp.renameTo(file)
        }
    }

    companion object {
        fun today(): Long = LocalDate.now().toEpochDay()
    }
}
