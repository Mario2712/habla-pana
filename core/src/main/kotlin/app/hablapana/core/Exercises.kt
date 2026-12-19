package app.hablapana.core

import kotlin.random.Random

/** Stellt den Übungsmix einer Lektion zusammen und liefert Hilfen für die Übungsarten. */
object Exercises {
    private val punctuation = Regex("^[¡¿\"“„(]+|[.,;:!?\"“”)]+$")

    /** Eigennamen: Wörter, die in der Lektion auch mitten im Satz großgeschrieben vorkommen. */
    fun names(lesson: Lesson): Set<String> {
        val texts = lesson.steps.flatMap {
            when (it) {
                is Step.Practice -> listOf(it.es)
                is Step.Dialog -> it.lines.map { l -> l.es }
                else -> emptyList()
            }
        }
        return texts.flatMap { t -> t.split(" ").drop(1).map(::clean) }
            .filter { it.firstOrNull()?.isUpperCase() == true }
            .toSet()
    }

    fun clean(token: String): String = token.replace(punctuation, "")

    /** Wortkärtchen für den Satzbau: ohne Satzzeichen, erstes Wort klein (außer Eigennamen). */
    fun tiles(es: String, names: Set<String>): List<String> =
        es.split(" ").map(::clean).filter { it.isNotBlank() }.mapIndexed { i, w ->
            if (i == 0 && w !in names) w.replaceFirstChar { it.lowercase() } else w
        }

    /** Stimmt die getippte Reihenfolge? Vergleich ohne Satzzeichen und Akzente. */
    fun isCorrectOrder(chosen: List<String>, es: String): Boolean =
        AnswerMatcher.normalize(chosen.joinToString(" ")) == AnswerMatcher.normalize(es)

    /**
     * Übungsmix: alle von Hand geschriebenen Aufgaben der Lektion plus automatisch erzeugte
     * Satzbau-, Paare- und Höraufgaben aus Übungssätzen und Vokabeln, gemischt.
     */
    fun mix(lesson: Lesson, random: Random = Random.Default, size: Int = 14): List<Step> {
        val practices = lesson.steps.filterIsInstance<Step.Practice>()
            .filter { it.es.split(" ").size in 3..9 }
            .distinctBy { it.es }
        val names = names(lesson)
        val allWords = practices.flatMap { tiles(it.es, names) }.distinct()

        val builds = practices.shuffled(random).take(4).map { p ->
            val own = tiles(p.es, names).map { it.lowercase() }.toSet()
            val extra = allWords.filter { it.lowercase() !in own }.shuffled(random).take(2)
            Step.Build(p.de, p.es, extra)
        }
        val listens = practices.shuffled(random).take(3).mapNotNull { p ->
            val wrong = practices.filter { it.de != p.de }.shuffled(random).take(2).map { it.de }
            if (wrong.size < 2) return@mapNotNull null
            val options = (wrong + p.de).shuffled(random)
            Step.Listen(p.es, options, options.indexOf(p.de))
        }
        val pairs = lesson.words.filter { '/' !in it.es && it.es.length <= 22 }.shuffled(random)
        val matches = pairs.chunked(5).filter { it.size >= 4 }.take(2).map { chunk ->
            Step.Match(chunk.map { WordPair(it.es, it.de) })
        }

        val patterns = lesson.steps.filterIsInstance<Step.Pattern>().flatMap { Patterns.generate(it, random, 2) }
        val transforms = lesson.steps.filterIsInstance<Step.Transform>().shuffled(random).take(3)
        val authored = (lesson.exercises + lesson.steps.filterIsInstance<Step.Speak>() + transforms).shuffled(random)
        val generated = (builds + listens + matches + patterns).shuffled(random)
        val picked = (authored + generated).take(maxOf(size, authored.size))
        return picked.shuffled(random)
    }
}
