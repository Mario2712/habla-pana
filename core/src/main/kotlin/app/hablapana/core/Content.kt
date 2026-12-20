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
        lesson.steps.forEachIndexed { i, step -> p += check(step, "$where, Schritt ${i + 1}") }
        lesson.exercises.forEachIndexed { i, step -> p += check(step, "$where, Übung ${i + 1}") }
        val explains = lesson.steps.count { it is Step.Explain && !it.isCulture }
        val practices = lesson.steps.count { it is Step.Practice }
        if (practices < 2 * explains) {
            p += "$where: zu wenig Übung ($practices Übungen auf $explains Erklärungen, mindestens doppelt so viele nötig)"
        }
        if (lesson.goals.isEmpty()) p += "$where: keine Ziele (Kannst du das?)"
        if (lesson.homework.isBlank()) p += "$where: keine Aufgabe für den Alltag"
        lesson.travel.forEach { if (it.es.isBlank() || it.de.isBlank()) p += "$where: Spickzettel-Satz unvollständig" }
        val newWords = lesson.words.size
        if (newWords > 30) p += "$where: zu viele neue Wörter ($newWords)"
        return p
    }

    /** Prüft einen einzelnen Schritt (z. B. für Trainingsaufgaben außerhalb der Lektionen). */
    fun checkStep(step: Step, at: String): List<String> = check(step, at)

    private fun check(step: Step, at: String): List<String> {
        val p = mutableListOf<String>()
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
                is Step.Build -> {
                    val n = Exercises.tiles(step.es, emptySet()).size
                    if (n < 2 || n > 10) p += "$at: Satzbau braucht 2 bis 10 Wörter (hat $n)"
                }
                is Step.Match -> if (step.pairs.size !in 3..6) p += "$at: Paare finden braucht 3 bis 6 Paare"
                is Step.Listen -> {
                    if (step.options.size < 2) p += "$at: Hören braucht mindestens 2 Antworten"
                    if (step.answer !in step.options.indices) p += "$at: richtige Antwort außerhalb der Liste"
                }
                is Step.Gap -> {
                    if (step.es.split(GAP).size != 2) p += "$at: Lückentext braucht genau eine Lücke ($GAP)"
                    if (step.answer !in step.options.indices) p += "$at: richtige Antwort außerhalb der Liste"
                }
                is Step.Discover -> {
                    if (step.examples.size < 2) p += "$at: Entdecken braucht mindestens 2 Beispiele"
                    if (step.answer !in step.options.indices) p += "$at: richtige Antwort außerhalb der Liste"
                }
                is Step.Pattern -> {
                    val keys = Patterns.placeholders(step.es)
                    if (keys != Patterns.placeholders(step.de)) p += "$at: Platzhalter in es und de verschieden"
                    keys.filter { step.slots[it].isNullOrEmpty() }.forEach { p += "$at: Baustein {$it} hat keine Werte" }
                    if (keys.isNotEmpty() && keys.all { !step.slots[it].isNullOrEmpty() }) {
                        Patterns.generate(step, kotlin.random.Random(0), 50).forEach {
                            if (it.es.split(" ").size > 16) p += "$at: erzeugter Satz zu lang: ${it.es}"
                        }
                    }
                }
                is Step.Transform -> {
                    if (step.from.isBlank() || step.task.isBlank() || step.es.isBlank()) p += "$at: Umbauen unvollständig"
                    // Satzzeichen zählen mit: Aus einer Aussage eine Frage machen ist auch ein Umbau
                    if (step.from.trim().lowercase() == step.es.trim().lowercase()) p += "$at: Umbauen ohne Änderung"
                    if (step.es.split(" ").size > 16) p += "$at: Umbau-Satz zu lang"
                }
                is Step.Goals -> if (step.items.isEmpty()) p += "$at: Ziele-Liste leer"
                is Step.Grammar -> {
                    if (step.rows.isEmpty()) p += "$at: Grammatik-Tabelle ohne Zeilen"
                    val width = if (step.header.isNotEmpty()) step.header.size else step.rows.firstOrNull()?.size ?: 0
                    if (step.rows.any { it.size != width }) p += "$at: Grammatik-Zeilen unterschiedlich lang"
                    if (step.speak.any { it !in 0 until width }) p += "$at: Vorlese-Spalte außerhalb der Tabelle"
                }
                is Step.Speak -> {
                    if (step.checks.isEmpty()) p += "$at: Erzähl mal braucht eine Checkliste"
                    step.checks.forEach { if (it.keywords.isEmpty()) p += "$at: Punkt „${it.label}“ ohne Stichwörter" }
                }
                is Step.Respond -> {
                    if (step.accepted.isEmpty()) p += "$at: Antworten braucht mindestens eine richtige Antwort"
                    if (step.prompt.isBlank()) p += "$at: Frage fehlt"
                }
            }
        return p
    }
}
