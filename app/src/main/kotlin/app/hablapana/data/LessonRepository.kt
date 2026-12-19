package app.hablapana.data

import android.content.Context
import app.hablapana.core.Content
import app.hablapana.core.Lesson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking

/** Liest die Lektionen aus den App-Assets. */
class LessonRepository(private val context: Context) {
    val all: List<Lesson> by lazy {
        val files = context.assets.list("lessons").orEmpty().filter { it.endsWith(".json") }
        // Die Dateien parallel einlesen: 40 Lektionen, auf allen Kernen verteilt
        runBlocking(Dispatchers.Default) {
            files.map { name ->
                async {
                    context.assets.open("lessons/$name").bufferedReader().use { Content.parseLesson(it.readText()) }
                }
            }.awaitAll()
        }.sortedBy { it.number }
    }

    /** Werkzeugkasten: Zusatzlektionen, freigeschaltet nach einer bestimmten Lektion */
    val toolbox: List<Lesson> by lazy {
        context.assets.list("toolbox").orEmpty().filter { it.endsWith(".json") }.map { name ->
            context.assets.open("toolbox/$name").bufferedReader().use { Content.parseLesson(it.readText()) }
        }.sortedBy { it.number }
    }

    /** Alle Lektionen: die 40 Hauptlektionen und der Werkzeugkasten */
    val everything: List<Lesson> get() = all + toolbox

    /** Lektionen nach Kapitel gruppiert, einmal berechnet. */
    val byChapter: Map<String, List<Lesson>> by lazy { all.groupBy { it.chapter } }

    fun byId(id: String): Lesson? = all.firstOrNull { it.id == id } ?: toolbox.firstOrNull { it.id == id }
}
