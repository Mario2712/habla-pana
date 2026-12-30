package app.hablapana.core

import kotlin.math.ceil

/** Trefferquote einer Übungsart im täglichen Mix. */
data class KindStat(val label: String, val icon: String, val seen: Int, val wrong: Int) {
    val accuracy: Int? get() = if (seen == 0) null else (seen - wrong) * 100 / seen
}

/** Wortschatz eines Kapitels: neu (noch nicht wiederholt), am Lernen, sicher (beide Richtungen ab 3 Wochen Abstand). */
data class ChapterWords(val chapter: String, val total: Int, val new: Int, val learning: Int, val sure: Int)

/** Eine Lektion mit vielen Fehlern im täglichen Mix. */
data class HardLesson(val lesson: Lesson, val seen: Int, val wrong: Int) {
    val accuracy: Int get() = (seen - wrong) * 100 / seen
}

/** Prognose aus dem bisherigen Tempo; Tage als Tageszahl (wie [ProgressRepository.today]). */
data class Forecast(
    val perWeek: Double,
    val chapter: String?,
    val chapterLeft: Int,
    val chapterDay: Long?,
    val courseLeft: Int,
    val courseDay: Long?,
)

/** Auswertungen für die Statistik: wo du stehst und was du als Nächstes üben solltest. */
object Insights {
    private val KINDS = listOf(
        Triple("p:", "Sprechen", "🗣️"), Triple("t:", "Umbauen", "🔄"), Triple("l:", "Hören", "👂"),
        Triple("g:", "Lückentext", "✏️"), Triple("r:", "Antworten", "💬"),
    )

    /** Trefferquote je Übungsart, aus dem Lernstand des täglichen Mixes (und der Kapiteltests). */
    fun byKind(p: Progress): List<KindStat> = KINDS.map { (prefix, label, icon) ->
        val stats = p.items.filterKeys { it.startsWith(prefix) }.values
        KindStat(label, icon, stats.sumOf { it.seen }, stats.sumOf { it.wrong })
    }

    /** Wortschatz je Kapitel, für Kapitel mit mindestens einer abgeschlossenen Lektion. */
    fun wordsByChapter(p: Progress, lessons: List<Lesson>): List<ChapterWords> =
        ChapterTests.chapters(lessons).filter { (_, ls) -> ls.any { p.isCompleted(it.id) } }.map { (name, ls) ->
            val words = ls.flatMap { it.words }.map { it.es }.distinct()
            var new = 0; var learning = 0; var sure = 0
            for (w in words) {
                val cards = listOfNotNull(p.cards["w:$w:es"], p.cards["w:$w:de"])
                when {
                    cards.size == 2 && cards.all { it.interval >= 21 } -> sure++
                    cards.any { !it.isNew } -> learning++
                    else -> new++
                }
            }
            ChapterWords(name, words.size, new, learning, sure)
        }

    /** Die abgeschlossenen Lektionen mit der niedrigsten Trefferquote im Mix (mindestens [minSeen] Versuche, mindestens ein Fehler). */
    fun hardest(p: Progress, lessons: List<Lesson>, n: Int = 3, minSeen: Int = 4): List<HardLesson> {
        val main = lessons.filter { !it.isToolbox && p.isCompleted(it.id) }
        val lessonOf = DailyMix.pool(main).associate { it.key to it.lesson }
        val byLesson = p.items.entries.mapNotNull { (k, s) -> lessonOf[k]?.let { it to s } }.groupBy({ it.first }, { it.second })
        return byLesson.mapNotNull { (num, stats) ->
            val seen = stats.sumOf { it.seen }; val wrong = stats.sumOf { it.wrong }
            val lesson = main.firstOrNull { it.number == num }
            if (lesson == null || seen < minSeen || wrong == 0) null else HardLesson(lesson, seen, wrong)
        }.sortedWith(compareBy<HardLesson>({ it.accuracy }, { -it.wrong })).take(n)
    }

    /**
     * Prognose: Tempo der letzten vier Wochen (sonst seit der ersten Lektion), daraus das voraussichtliche Ende
     * des aktuellen Kapitels und des ganzen Kurses. Null, solange noch keine zwei Lektionen geschafft sind.
     */
    fun forecast(p: Progress, lessons: List<Lesson>, today: Long): Forecast? {
        val main = lessons.filter { !it.isToolbox }
        val days = main.mapNotNull { p.completed[it.id] }.sorted()
        if (days.size < 2) return null
        val recent = days.count { it > today - 28 }
        val perWeek = if (recent >= 2) recent / 4.0 else days.size * 7.0 / (today - days.first() + 1).coerceAtLeast(7)
        if (perWeek <= 0.0) return null
        fun dayFor(left: Int): Long? = if (left == 0) null else today + ceil(left / perWeek * 7).toLong()
        val next = main.firstOrNull { !p.isCompleted(it.id) }
        val chapterLeft = next?.let { n -> main.count { it.chapter == n.chapter && !p.isCompleted(it.id) } } ?: 0
        val courseLeft = main.count { !p.isCompleted(it.id) }
        return Forecast(perWeek, next?.chapter, chapterLeft, dayFor(chapterLeft), courseLeft, dayFor(courseLeft))
    }
}
