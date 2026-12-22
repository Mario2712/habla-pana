package app.hablapana.core

import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Ein Satz im Lauf-Modus: deutsch vorgelesen, spanisch beantwortet.
 * Beim Umbauen ist [de] die Anweisung und [from] der spanische Ausgangssatz.
 */
/** [say]: wie die Aufgabe vorgelesen wird, wenn sie Deutsch und Zielsprache mischt (sonst [de] auf Deutsch) */
data class RunItem(val de: String, val es: String, val from: String? = null, val say: List<Segment> = emptyList())

/** Ein Baustein dessen, was der Lauf-Modus abspielt. */
sealed interface Cue {
    /** Etwas vorlesen (Erklärung, Dialogzeile, Ansage). */
    data class Say(val text: String, val lang: Lang, val pitch: Float = 1f, val region: String? = null) : Cue
    /** Satz vorlesen, Denkpause, Lösung. */
    data class Prompt(val item: RunItem) : Cue
    /** Stille, z. B. zum freien Sprechen. */
    data class Pause(val millis: Long) : Cue
}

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

    /**
     * Ablauf für das Satztraining: Begrüßung, Sätze, alle 10 Sätze eine Zwischenansage,
     * am Ende die schwierigen Wörter, Verabschiedung.
     */
    fun cues(items: List<RunItem>, hard: List<RunItem> = emptyList(), announce: Boolean = true): List<Cue> {
        val extra = hard.filter { h -> items.none { it.es == h.es } }
        val all = items + extra
        if (all.isEmpty()) return emptyList()
        val out = mutableListOf<Cue>(Cue.Say("Lauf-Modus. Hör den deutschen Satz und sag ihn laut auf ${Language.current.name}. Los geht's!", Lang.DE))
        all.forEachIndexed { i, item ->
            if (extra.isNotEmpty() && i == items.size) {
                out += Cue.Say("Und jetzt nochmal die schwierigen Wörter aus deinem Wiederholungsstapel.", Lang.DE)
            } else if (announce && i > 0 && i % 10 == 0) {
                val left = all.size - i
                out += Cue.Say("Noch $left ${if (left == 1) "Satz" else "Sätze"}. Weiter so!", Lang.DE)
            }
            out += Cue.Prompt(item)
        }
        out += Cue.Say(Language.current.phrases.veryGood, Lang.ES)
        out += Cue.Say("Geschafft. Bis zum nächsten Lauf!", Lang.DE)
        return out
    }

    /** Geschätzte Dauer in Minuten (Sprechen etwa 13 Zeichen pro Sekunde, dazu die Pausen). */
    fun minutes(cues: List<Cue>, pauseFactor: Float = 1f, repeat: Boolean = true): Int {
        fun talk(t: String) = 400 + t.length * 1000L / 13
        val ms = cues.sumOf { c ->
            when (c) {
                is Cue.Say -> talk(c.text) + 300
                is Cue.Pause -> c.millis
                is Cue.Prompt -> talk(c.item.de) + (c.item.from?.let(::talk) ?: 0) +
                    pauseMillis(c.item.es, pauseFactor) + talk(c.item.es) * (if (repeat) 2 else 1) +
                    pauseMillis(c.item.es, pauseFactor * 0.7f)
            }
        }
        return ((ms + 30_000) / 60_000).toInt().coerceAtLeast(1)
    }

    /** Unter diesem Ease-Wert gilt eine Karte als schwierig (nach „Schwer“ oder „Nochmal“). */
    const val HARD_EASE = 2.4

    /** Denkpause nach dem deutschen Satz: länger bei längeren Sätzen. */
    fun pauseMillis(es: String, factor: Float = 1f): Long = ((1500 + 450 * words(es)) * factor).toLong()

    private fun words(s: String) = s.split(" ").count { it.isNotBlank() }
}
