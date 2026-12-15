package app.hablapana.core

import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random

/** Ein Satz im Lauf-Modus: deutsch vorgelesen, spanisch beantwortet. */
data class RunItem(val de: String, val es: String)

/** Stellt die Sätze für den Lauf-Modus zusammen und berechnet die Denkpausen. */
object RunPlan {
    /** Ungefähre Dauer eines Satzes im Lauf-Modus (Vorlesen, Pause, Lösung) in Sekunden. */
    private const val SECONDS_PER_ITEM = 15

    fun itemsForMinutes(minutes: Int): Int = max(5, minutes * 60 / SECONDS_PER_ITEM)

    /**
     * Mischung aus Übungssätzen (60 %), neuen Satzbaukasten-Sätzen (30 %) und Vokabeln (10 %).
     * Lange Sätze bleiben draußen: Beim Laufen soll man sie im Kopf behalten können.
     */
    fun items(lessons: List<Lesson>, count: Int, random: Random = Random.Default): List<RunItem> {
        val practices = lessons.flatMap { it.steps.filterIsInstance<Step.Practice>() }
            .filter { words(it.es) <= 12 }
            .map { RunItem(it.de, it.es) }
            .distinctBy { it.es }
        val patterns = lessons.flatMap { it.steps.filterIsInstance<Step.Pattern>() }
            .flatMap { Patterns.generate(it, random, 3) }
            .map { RunItem(it.de, it.es) }
        val vocab = lessons.flatMap { it.words }
            .filter { '/' !in it.es && '…' !in it.es }
            .map { RunItem(it.de, it.es) }

        val chosen = LinkedHashMap<String, RunItem>()
        fun add(list: List<RunItem>, n: Int) {
            list.shuffled(random).filter { it.es !in chosen }.take(n).forEach { chosen[it.es] = it }
        }
        add(practices, (count * 0.6).roundToInt())
        add(patterns, (count * 0.3).roundToInt())
        add(vocab, count / 10)
        if (chosen.size < count) add(practices + patterns + vocab, count - chosen.size)
        return chosen.values.shuffled(random).take(count)
    }

    /**
     * Schwierige Wörter aus dem Wiederholungsstapel (schon mal vergessen oder als schwer bewertet),
     * am liebsten mit ihrem Beispielsatz aus der Lektion. Die schwierigsten zuerst.
     */
    fun hardItems(cards: Collection<Card>, max: Int = 8): List<RunItem> =
        cards.filter { it.lapses > 0 || it.ease < HARD_EASE }
            .sortedWith(compareBy<Card>({ it.ease }, { -it.lapses }))
            .map { c ->
                val example = c.example
                val exampleDe = c.exampleDe
                when {
                    example != null && exampleDe != null && words(example) <= 12 -> RunItem(exampleDe, example)
                    c.frontLang == Lang.ES -> RunItem(c.back, c.front)
                    else -> RunItem(c.front, c.back)
                }
            }
            .distinctBy { it.es }
            .take(max)

    /** Unter diesem Ease-Wert gilt eine Karte als schwierig (nach „Schwer“ oder „Nochmal“). */
    const val HARD_EASE = 2.4

    /** Denkpause nach dem deutschen Satz: länger bei längeren Sätzen. */
    fun pauseMillis(es: String, factor: Float = 1f): Long = ((1500 + 450 * words(es)) * factor).toLong()

    private fun words(s: String) = s.split(" ").count { it.isNotBlank() }
}
