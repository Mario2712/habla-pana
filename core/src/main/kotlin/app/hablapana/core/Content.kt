package app.hablapana.core

import kotlinx.serialization.json.Json

object Content {
    val json = Json {
        ignoreUnknownKeys = true
        classDiscriminator = "type"
    }

    fun parseLesson(text: String): Lesson = json.decodeFromString(Lesson.serializer(), text)

    /**
     * Prüft eine Lektion auf Fehler und auf die didaktischen Regeln
     * (genug Übung, kleine Schritte). Gibt eine Liste von Problemen zurück; leer = in Ordnung.
     */
    fun validate(lesson: Lesson): List<String> {
        val p = mutableListOf<String>()
        val where = "Lektion ${lesson.number} (${lesson.id})"
        if (lesson.steps.isEmpty()) p += "$where: keine Schritte"
        lesson.steps.forEachIndexed { i, step ->
            val at = "$where, Schritt ${i + 1}"
            when (step) {
                is Step.Section -> if (step.title.isBlank()) p += "$at: Überschrift fehlt"
                is Step.Explain -> {
                    if (step.segments.isEmpty()) p += "$at: Erklärung ohne Text"
                    step.segments.forEach {
                        if ((it.de == null) == (it.es == null)) p += "$at: Abschnitt braucht genau eines von de/es"
                        if (it.text.isBlank()) p += "$at: leerer Abschnitt"
                    }
                }
                is Step.Vocab -> {
                    if (step.words.isEmpty()) p += "$at: Vokabelliste leer"
                    step.words.forEach { if (it.es.isBlank() || it.de.isBlank()) p += "$at: Vokabel unvollständig" }
                }
                is Step.Practice -> {
                    if (step.de.isBlank() || step.es.isBlank()) p += "$at: Übung unvollständig"
                    if (step.es.split(" ").size > 16) p += "$at: Übungssatz zu lang"
                }
                is Step.Dialog -> {
                    if (step.lines.size < 2) p += "$at: Dialog zu kurz"
                    step.lines.forEach { if (it.es.isBlank() || it.de.isBlank()) p += "$at: Dialogzeile unvollständig" }
                }
                is Step.Quiz -> {
                    if (step.options.size < 2) p += "$at: Quiz braucht mindestens 2 Antworten"
                    if (step.answer !in step.options.indices) p += "$at: richtige Antwort außerhalb der Liste"
                }
            }
        }
        val explains = lesson.steps.count { it is Step.Explain }
        val practices = lesson.steps.count { it is Step.Practice }
        if (practices < 2 * explains) {
            p += "$where: zu wenig Übung ($practices Übungen auf $explains Erklärungen, mindestens doppelt so viele nötig)"
        }
        val newWords = lesson.words.size
        if (newWords > 30) p += "$where: zu viele neue Wörter ($newWords)"
        return p
    }
}
