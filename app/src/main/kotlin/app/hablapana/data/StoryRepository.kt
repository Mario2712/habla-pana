package app.hablapana.data

import android.content.Context
import app.hablapana.core.Content
import app.hablapana.core.Story

/** Liest die Hörgeschichten aus den App-Assets, sortiert nach Kapitel. */
class StoryRepository(private val context: Context) {
    val all: List<Story> by lazy {
        context.assets.list("stories").orEmpty().filter { it.endsWith(".json") }.map { name ->
            context.assets.open("stories/$name").bufferedReader().use {
                Content.json.decodeFromString(Story.serializer(), it.readText())
            }
        }.sortedBy { it.after }
    }

    fun byId(id: String): Story? = all.firstOrNull { it.id == id }
}
