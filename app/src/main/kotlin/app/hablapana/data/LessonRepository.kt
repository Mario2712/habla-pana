package app.hablapana.data

import android.content.Context
import app.hablapana.core.Content
import app.hablapana.core.Lesson

/** Liest die Lektionen aus den App-Assets. */
class LessonRepository(private val context: Context) {
    val all: List<Lesson> by lazy {
        val files = context.assets.list("lessons").orEmpty().filter { it.endsWith(".json") }
        files.map { name ->
            context.assets.open("lessons/$name").bufferedReader().use { Content.parseLesson(it.readText()) }
        }.sortedBy { it.number }
    }

    fun byId(id: String): Lesson? = all.firstOrNull { it.id == id }
}
