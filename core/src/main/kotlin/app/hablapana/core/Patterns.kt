package app.hablapana.core

import kotlin.random.Random

/** Satzbaukasten: erzeugt aus Mustern mit Platzhaltern immer neue Übungssätze. */
object Patterns {
    private val slot = Regex("\\{(\\w+)}")

    fun placeholders(template: String): Set<String> = slot.findAll(template).map { it.groupValues[1] }.toSet()

    /** Bis zu [n] verschiedene Sätze; nie mehr, als es Kombinationen gibt. */
    fun generate(p: Step.Pattern, random: Random = Random.Default, n: Int = p.count): List<Step.Practice> {
        val keys = placeholders(p.es).toList()
        val total = keys.fold(1L) { acc, k -> acc * (p.slots[k]?.size ?: 1) }
        val want = minOf(n.toLong(), total).toInt()
        val seen = mutableSetOf<String>()
        val out = mutableListOf<Step.Practice>()
        var tries = 0
        while (out.size < want && tries < 500) {
            tries++
            val pick = keys.associateWith { p.slots.getValue(it).random(random) }
            val es = fill(p.es, pick) { it.es }
            if (!seen.add(es)) continue
            out += Step.Practice(de = fill(p.de, pick) { it.de }, es = es)
        }
        return out
    }

    /** Muster aus mehreren Lektionen gemischt: je Muster ein paar Sätze. */
    fun mixAll(lessons: List<Lesson>, random: Random = Random.Default, size: Int = 12): List<Step> =
        lessons.flatMap { it.steps.filterIsInstance<Step.Pattern>() }
            .shuffled(random)
            .flatMap { generate(it, random, 2) }
            .shuffled(random)
            .take(size)

    private fun fill(template: String, pick: Map<String, WordPair>, part: (WordPair) -> String): String =
        capitalize(slot.replace(template) { part(pick.getValue(it.groupValues[1])) })

    /** Erster Buchstabe groß, auch nach ¿ oder ¡. */
    fun capitalize(s: String): String {
        val i = s.indexOfFirst { it.isLetter() }
        return if (i < 0) s else s.substring(0, i) + s[i].uppercaseChar() + s.substring(i + 1)
    }

    /** Welche Punkte der Checkliste kamen im Gesagten vor? */
    fun checked(step: Step.Speak, said: List<String>): Set<Int> {
        val text = " " + said.joinToString(" ") { AnswerMatcher.normalize(it) } + " "
        return step.checks.indices.filter { i ->
            step.checks[i].keywords.any { k -> text.contains(" " + AnswerMatcher.normalize(k) + " ") }
        }.toSet()
    }
}
