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

    /** Lektionen nach Kapitel gruppiert, einmal berechnet. */
    val byChapter: Map<String, List<Lesson>> by lazy { all.groupBy { it.chapter } }

    fun byId(id: String): Lesson? = all.firstOrNull { it.id == id }
}
