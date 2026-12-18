package app.hablapana.core

import kotlinx.serialization.Serializable

/**
 * Szene: ein ganzes Gespräch zum Durchspielen. Eine Figur spricht, du antwortest frei;
 * je nachdem, was du sagst, geht das Gespräch anders weiter. Ohne KI: mögliche Antworten
 * werden an Stichwörtern erkannt.
 */
@Serializable
data class Scene(
    val id: String,
    val title: String,
    val subtitle: String = "",
    val cover: String = "🎭",
    /** Freigeschaltet nach dieser Lektion */
    val after: Int,
    /** Die Situation auf Deutsch, vor dem Start */
    val setting: String,
    /** Figur → "f" oder "m" (für die Stimme) */
    val voices: Map<String, String> = emptyMap(),
    val start: String,
    val nodes: Map<String, SceneNode>,
) {
    fun isFemale(speaker: String) = voices[speaker] == "f"
}

/** Ein Wechsel: Die Figur sagt etwas, dann bist du dran (oder das Gespräch endet). */
@Serializable
data class SceneNode(
    val speaker: String,
    val es: String,
    val de: String,
    /** Was du jetzt tun sollst, auf Deutsch */
    val task: String = "",
    /** Mögliche Antworten; leer = Ende der Szene */
    val options: List<SceneOption> = emptyList(),
) {
    val isEnd: Boolean get() = options.isEmpty()
}

/** Eine mögliche Antwort: erkannt an Stichwörtern, mit Beispielsatz als Hilfe. */
@Serializable
data class SceneOption(
    /** Kurz auf Deutsch, was man sagt (für die Hilfe) */
    val label: String,
    /**
     * Stichwörter; eines davon muss als ganzes Wort (oder Wortfolge) vorkommen.
     * Mit * am Ende zählt auch ein Wortanfang (reserv* → reserva, reservación). Leer = jede Antwort passt
     */
    val keywords: List<String>,
    /** Beispielantwort auf Spanisch */
    val example: String,
    val exampleDe: String = "",
    val next: String,
)

object Scenes {
    /**
     * Welche Antwort passt zum Gehörten? Die mit den meisten Treffern;
     * bei Gleichstand die erste. Eine Option ohne Stichwörter passt immer (als Rückfall).
     * Gibt den Index zurück oder null, wenn nichts passt.
     */
    fun choose(node: SceneNode, heard: List<String>): Int? {
        var best: Int? = null
        var bestScore = 0
        for (h in heard) {
            val text = " " + AnswerMatcher.normalize(h) + " "
            node.options.forEachIndexed { i, o ->
                val hits = o.keywords.count { k -> matches(text, k) }
                val close = AnswerMatcher.check(listOf(h), listOf(o.example)).verdict == AnswerMatcher.Verdict.CORRECT
                val score = hits + if (close) 10 else 0
                if (score > bestScore) { best = i; bestScore = score }
            }
            if (best != null) return best
        }
        return node.options.indexOfFirst { it.keywords.isEmpty() }.takeIf { it >= 0 }
    }

    private fun matches(text: String, keyword: String): Boolean {
        val prefix = keyword.endsWith("*")
        val k = AnswerMatcher.normalize(keyword.removeSuffix("*"))
        if (k.isEmpty()) return false
        return if (prefix) text.contains(" $k") else text.contains(" $k ")
    }

    /** Prüft eine Szene: alle Ziele vorhanden, alles erreichbar, jedes Beispiel wird richtig erkannt. */
    fun validate(scene: Scene): List<String> {
        val p = mutableListOf<String>()
        val at = "Szene ${scene.id}"
        if (scene.start !in scene.nodes) p += "$at: Start „${scene.start}“ fehlt"
        scene.nodes.forEach { (id, node) ->
            if (node.es.isBlank() || node.de.isBlank()) p += "$at/$id: Text fehlt"
            if (!node.isEnd && node.task.isBlank()) p += "$at/$id: Aufgabe fehlt"
            node.options.forEachIndexed { i, o ->
                if (o.next !in scene.nodes) p += "$at/$id: Ziel „${o.next}“ fehlt"
                if (o.example.isBlank()) p += "$at/$id: Beispiel fehlt"
                if (o.keywords.isNotEmpty() && choose(node, listOf(o.example)) != i) {
                    p += "$at/$id: Beispiel „${o.example}“ wird nicht als „${o.label}“ erkannt"
                }
            }
        }
        val seen = mutableSetOf<String>()
        val todo = ArrayDeque(listOf(scene.start))
        while (todo.isNotEmpty()) {
            val id = todo.removeFirst()
            if (!seen.add(id)) continue
            scene.nodes[id]?.options?.forEach { todo += it.next }
        }
        (scene.nodes.keys - seen).forEach { p += "$at/$it: nicht erreichbar" }
        if (scene.nodes.values.none { it.isEnd }) p += "$at: kein Ende"
        return p
    }

    /** Kürzester Weg zum Ende, in Antworten gezählt (für die Anzeige „ca. N Antworten“). */
    fun turns(scene: Scene): Int {
        var level = listOf(scene.start)
        val seen = mutableSetOf<String>()
        var n = 0
        while (level.isNotEmpty()) {
            if (level.any { scene.nodes[it]?.isEnd == true }) return n
            seen += level
            level = level.flatMap { scene.nodes[it]?.options.orEmpty().map { o -> o.next } }.filter { it !in seen }.distinct()
            n++
        }
        return n
    }
}
