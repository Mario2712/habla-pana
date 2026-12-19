package app.hablapana.data

import android.content.Context
import app.hablapana.core.Content
import app.hablapana.core.Scene

/** Liest die Szenen aus den App-Assets, sortiert nach der Lektion, ab der sie freigeschaltet sind. */
class SceneRepository(private val context: Context) {
    val all: List<Scene> by lazy {
        context.assets.list("scenes").orEmpty().filter { it.endsWith(".json") }.map { name ->
            context.assets.open("scenes/$name").bufferedReader().use {
                Content.json.decodeFromString(Scene.serializer(), it.readText())
            }
        }.sortedWith(compareBy({ it.after }, { it.id }))
    }

    fun byId(id: String): Scene? = all.firstOrNull { it.id == id }
}
