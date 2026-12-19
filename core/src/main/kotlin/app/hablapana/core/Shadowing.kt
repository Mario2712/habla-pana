package app.hablapana.core

import kotlin.random.Random

/** Ein Wort des Vorbilds und ob es beim Nachsprechen erkannt wurde. */
data class ShadowWord(val text: String, val heard: Boolean)

/** Nachsprechen: Satz hören, sofort mitsprechen, Wort für Wort vergleichen. */
object Shadowing {
    const val ROUND = 10

    /** Sätze zum Nachsprechen: Übungssätze und Dialogzeilen mit 4 bis 12 Wörtern, neuere Lektionen bevorzugt. */
    fun pick(lessons: List<Lesson>, random: Random = Random.Default, n: Int = ROUND): List<WordPair> {
        if (lessons.isEmpty()) return emptyList()
        val recent = lessons.sortedByDescending { it.number }.take(3).map { it.id }.toSet()
        val pool = lessons.flatMap { l ->
            val sentences = l.steps.flatMap { s ->
                when (s) {
                    is Step.Practice -> listOf(WordPair(s.es, s.de))
                    is Step.Dialog -> s.lines.map { WordPair(it.es, it.de) }
                    else -> emptyList()
                }
            }.filter { words(it.es) in 4..12 }
            sentences.map { it to (l.id in recent) }
        }.distinctBy { it.first.es }
        val (fresh, old) = pool.partition { it.second }
        return (fresh.shuffled(random).take(n * 6 / 10) + old.shuffled(random)).map { it.first }.distinctBy { it.es }.take(n).shuffled(random)
    }

    /**
     * Vergleicht Wort für Wort. Für jede Erkennungs-Alternative wird gezählt, wie viele Wörter
     * des Vorbilds vorkommen; die beste Alternative zählt.
     */
    fun compare(expected: String, heard: List<String>): List<ShadowWord> {
        val shown = expected.split(" ").filter { it.isNotBlank() }
        val keys = shown.map { AnswerMatcher.normalize(it) }
        val best = heard.map { h -> AnswerMatcher.normalize(h).split(" ").toSet() }
            .maxByOrNull { set -> keys.count { it.isEmpty() || it in set } } ?: emptySet()
        return shown.mapIndexed { i, w -> ShadowWord(w, keys[i].isEmpty() || keys[i] in best) }
    }

    /** Anteil der erkannten Wörter in Prozent. */
    fun score(words: List<ShadowWord>): Int = if (words.isEmpty()) 0 else words.count { it.heard } * 100 / words.size

    private fun words(s: String) = s.split(" ").count { it.isNotBlank() }
}
