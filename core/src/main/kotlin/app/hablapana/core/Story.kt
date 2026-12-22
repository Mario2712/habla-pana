package app.hablapana.core

import kotlinx.serialization.Serializable

/**
 * Hörgeschichte in normalem Tempo: erst nur hören, dann Verständnisfragen,
 * dann der Text mit Übersetzung. Freigeschaltet nach der Lektion [after].
 */
@Serializable
data class Story(
    val id: String,
    val title: String,
    val subtitle: String = "",
    val cover: String = "🎧",
    val after: Int,
    /** Worum es geht, auf Deutsch, vor dem Hören */
    val intro: String,
    /** Sprecher → "f" oder "m" */
    val voices: Map<String, String> = emptyMap(),
    val lines: List<Line>,
    val questions: List<StoryQuestion>,
    /** Worthilfen für neue Wörter */
    val words: List<WordPair> = emptyList(),
    /** Sprecher → Region ihrer Stimme, z. B. "Pablo" → "ES" */
    val regions: Map<String, String> = emptyMap(),
) {
    fun isFemale(speaker: String) = voices[speaker] == "f"
}

@Serializable
data class StoryQuestion(val question: String, val options: List<String>, val answer: Int, val explanation: String = "")

object Stories {
    fun validate(story: Story): List<String> {
        val p = mutableListOf<String>()
        val at = "Geschichte ${story.id}"
        if (story.lines.size < 8) p += "$at: zu kurz (${story.lines.size} Sätze)"
        story.lines.forEachIndexed { i, l ->
            if (l.es.isBlank() || l.de.isBlank()) p += "$at, Satz ${i + 1}: Text fehlt"
            if (l.es.split(" ").size > 22) p += "$at, Satz ${i + 1}: zu lang"
        }
        if (story.questions.size < 3) p += "$at: zu wenig Fragen"
        story.questions.forEachIndexed { i, q ->
            if (q.options.size < 2 || q.answer !in q.options.indices) p += "$at, Frage ${i + 1}: Antworten fehlerhaft"
        }
        if (story.after !in 1..LAST_LESSON) p += "$at: after außerhalb 1–$LAST_LESSON"
        return p
    }
}
