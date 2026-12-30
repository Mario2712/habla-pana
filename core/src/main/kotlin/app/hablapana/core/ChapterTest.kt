package app.hablapana.core

import kotlin.random.Random

/**
 * Kapiteltest: ein ausführlicher, übergreifender Test in sechs Teilen (rund 44 Aufgaben):
 * Wörter, Hören, Sätze bilden, Umbauen und Muster, Antworten und ein Rückblick auf die Kapitel davor.
 * Jeder Teil beginnt mit einer Überschrift. Wörter fließen in die Lernkarten ein, alles andere in den täglichen Mix.
 */
object ChapterTests {
    data class Part(val id: String, val title: String, val text: String, val size: Int)

    val PARTS = listOf(
        Part("woerter", "Wörter", "Die Wörter des Kapitels: sagen, hören, zuordnen.", 10),
        Part("hoeren", "Hören", "Sätze verstehen und als Diktat zusammensetzen.", 8),
        Part("saetze", "Sätze bilden", "Deutsch hören, auf ${Language.current.name} sagen; Satzbau und Lücken.", 10),
        Part("umbauen", "Umbauen und Muster", "Sätze abwandeln und neue Sätze nach Muster bilden.", 6),
        Part("antworten", "Antworten", "Frei auf Fragen der Figuren antworten.", 4),
        Part("rueckblick", "Rückblick", "Sätze und Wörter aus den Kapiteln davor.", 9),
    )

    /** Aufgaben insgesamt, ohne Überschriften (ohne Kapitel davor ohne den Rückblick) */
    val SIZE = PARTS.sumOf { it.size }

    /** Kapitel der Hauptlektionen in Reihenfolge, mit ihren Lektionen. */
    fun chapters(lessons: List<Lesson>): List<Pair<String, List<Lesson>>> =
        lessons.filter { !it.isToolbox && it.chapter.isNotBlank() }.groupBy { it.chapter }.toList()

    fun isUnlocked(chapterLessons: List<Lesson>, progress: Progress): Boolean =
        progress.settings.unlockAll || chapterLessons.all { progress.isCompleted(it.id) }

    private val article = Regex("^(el|la|los|las|un|una) ", RegexOption.IGNORE_CASE)

    /**
     * @param chapterLessons die Lektionen des Kapitels
     * @param earlier Lektionen der Kapitel davor, für den Rückblick (leer beim ersten Kapitel)
     */
    fun build(chapterLessons: List<Lesson>, earlier: List<Lesson> = emptyList(), random: Random = Random.Default): List<DailyTask> {
        val pool = DailyMix.pool(chapterLessons)
        val used = mutableSetOf<String>()
        fun take(list: List<DailyTask>, n: Int, part: String): List<DailyTask> =
            spread(list.filter { it.key !in used }, n, random).onEach { used += it.key }.map { it.copy(part = part) }

        val parts = mutableMapOf<String, List<DailyTask>>()

        // 1. Wörter: sagen (Deutsch → Zielsprache), hören (Bedeutung wählen), ein Paare-Finden
        val words = testWords(chapterLessons, random)
        val woerter = mutableListOf<DailyTask>()
        val wordQueue = words.toMutableList()
        repeat(minOf(5, wordQueue.size)) { val (n, w) = wordQueue.removeAt(0); woerter += sayWord(n, w, "woerter") }
        repeat(minOf(4, wordQueue.size)) { val (n, w) = wordQueue.removeAt(0); hearWord(n, w, words, random, "woerter")?.let { woerter += it } }
        if (words.size >= 5) {
            val five = words.shuffled(random).take(5)
            woerter += DailyTask("m:" + five.joinToString("|") { it.second.es }, Step.Match(five.map { WordPair(it.second.es, it.second.de) }), five.first().first, "woerter")
        }
        woerter.forEach { used += it.key }
        parts["woerter"] = woerter

        // 2. Hören: Höraufgaben und Diktate
        val listens = take(pool.filter { it.step is Step.Listen }, 5, "hoeren")
        val dictations = take(pool.filter { (it.step as? Step.Practice)?.let { p -> Exercises.tiles(p.es, emptySet()).size in 3..9 } == true }, 3, "hoeren")
            .map { it.copy(key = "d:" + it.key, step = asBuild(it.step as Step.Practice, pool, random, listen = true)) }
        parts["hoeren"] = listens + dictations

        // 3. Sätze bilden: sprechen, Satzbau, Lücken
        val speak = take(pool.filter { it.step is Step.Practice }, 6, "saetze")
        val build = take(pool.filter { (it.step as? Step.Practice)?.let { p -> Exercises.tiles(p.es, emptySet()).size in 3..9 } == true }, 2, "saetze")
            .map { it.copy(key = "b:" + it.key, step = asBuild(it.step as Step.Practice, pool, random, listen = false)) }
        val gaps = take(pool.filter { it.step is Step.Gap }, 2, "saetze")
        parts["saetze"] = speak + build + gaps

        // 4. Umbauen und Muster
        val transforms = take(pool.filter { it.step is Step.Transform }, 4, "umbauen")
        val patterns = chapterLessons.flatMap { l -> l.steps.filterIsInstance<Step.Pattern>().map { l.number to it } }.shuffled(random)
            .take(6 - transforms.size)
            .mapNotNull { (n, p) -> Patterns.generate(p, random, 1).firstOrNull()?.let { DailyTask("pa:${it.es}", it, n, "umbauen") } }
            .filter { used.add(it.key) }
        parts["umbauen"] = transforms + patterns

        // 5. Antworten
        parts["antworten"] = take(pool.filter { it.step is Step.Respond }, 4, "antworten")

        // 6. Rückblick: Sätze und Wörter aus den Kapiteln davor
        val oldWords = testWords(earlier, random).filter { (_, w) -> "c:w:${w.es}:de" !in used && "c:w:${w.es}:es" !in used }
        val oldWordTasks = oldWords.take(2).map { (n, w) -> sayWord(n, w, "rueckblick") } +
            oldWords.drop(2).take(1).mapNotNull { (n, w) -> hearWord(n, w, oldWords, random, "rueckblick") }
        oldWordTasks.forEach { used += it.key }
        parts["rueckblick"] = take(DailyMix.pool(earlier).filter { it.step !is Step.Respond }, 6, "rueckblick") + oldWordTasks

        // Lücken füllen, damit jeder Teil seine Größe hat (aus Sprechübungen des Kapitels)
        for (p in PARTS) {
            val have = parts[p.id].orEmpty()
            if (p.id != "rueckblick" && have.size < p.size) {
                parts[p.id] = have + take(pool.filter { it.step is Step.Practice || it.step is Step.Transform }, p.size - have.size, p.id)
            }
        }

        val shown = PARTS.filter { parts[it.id].orEmpty().isNotEmpty() }
        return shown.flatMapIndexed { i, p ->
            val tasks = parts.getValue(p.id).shuffled(random)
            listOf(DailyTask("s:${p.id}", Step.Section("Teil ${i + 1} von ${shown.size} · ${p.title}", "${tasks.size} Aufgaben. ${p.text}"), 0, p.id)) + tasks
        }
    }

    private fun testWords(lessons: List<Lesson>, random: Random): List<Pair<Int, Word>> =
        lessons.flatMap { l -> l.words.map { l.number to it } }
            .filter { (_, w) -> "/" !in w.es && "(" !in w.es && w.es.split(" ").size <= 5 }
            .distinctBy { it.second.es }.shuffled(random)

    /** Wort sagen: Deutsch sehen, in der Zielsprache sprechen (mit und ohne Artikel richtig). */
    private fun sayWord(n: Int, w: Word, part: String): DailyTask {
        val bare = w.es.replace(article, "")
        return DailyTask("c:w:${w.es}:de", Step.Practice(de = w.de, es = w.es, alt = listOfNotNull(bare.takeIf { it != w.es }), note = w.note), n, part)
    }

    /** Wort hören: die Bedeutung aus drei wählen. */
    private fun hearWord(n: Int, w: Word, all: List<Pair<Int, Word>>, random: Random, part: String): DailyTask? {
        val others = all.map { it.second.de }.filter { it != w.de }.distinct().shuffled(random).take(2)
        return if (others.size < 2) null else DailyTask("c:w:${w.es}:es", Step.Listen(es = w.es, options = listOf(w.de) + others, answer = 0), n, part)
    }

    /** Gleichmäßig über die Lektionen verteilt: reihum aus jeder Lektion. */
    private fun spread(list: List<DailyTask>, n: Int, random: Random): List<DailyTask> {
        val byLesson = list.groupBy { it.lesson }.mapValues { it.value.shuffled(random).toMutableList() }
        val order = byLesson.keys.shuffled(random)
        val out = mutableListOf<DailyTask>()
        while (out.size < n && byLesson.values.any { it.isNotEmpty() }) {
            for (l in order) {
                val q = byLesson.getValue(l)
                if (q.isNotEmpty() && out.size < n) out += q.removeAt(0)
            }
        }
        return out
    }

    private fun asBuild(p: Step.Practice, pool: List<DailyTask>, random: Random, listen: Boolean): Step.Build {
        val own = Exercises.tiles(p.es, emptySet()).map { it.lowercase() }.toSet()
        val words = pool.mapNotNull { (it.step as? Step.Practice)?.es }.flatMap { Exercises.tiles(it, emptySet()) }.distinct()
        return Step.Build(p.de, p.es, words.filter { it.lowercase() !in own }.shuffled(random).take(2), listen = listen)
    }

    /** Aufgaben, die gewertet werden (ohne Überschriften). */
    fun isScored(t: DailyTask) = t.step !is Step.Section

    /** Ergebnis je Lektion des Kapitels: Lektionsnummer → (richtig, gesamt). */
    fun byLesson(tasks: List<DailyTask>, results: Map<Int, Boolean>, chapter: Set<Int>? = null): Map<Int, Pair<Int, Int>> =
        tasks.indices.filter { it in results && isScored(tasks[it]) && (chapter == null || tasks[it].lesson in chapter) }.groupBy { tasks[it].lesson }
            .mapValues { (_, idx) -> idx.count { results[it] == true } to idx.size }.toSortedMap()

    /** Ergebnis je Teil, in der Reihenfolge der Teile: Teil → (richtig, gesamt). */
    fun byPart(tasks: List<DailyTask>, results: Map<Int, Boolean>): List<Pair<Part, Pair<Int, Int>>> =
        PARTS.mapNotNull { p ->
            val idx = tasks.indices.filter { it in results && isScored(tasks[it]) && tasks[it].part == p.id }
            if (idx.isEmpty()) null else p to (idx.count { results[it] == true } to idx.size)
        }

    /** Wörter, die im Test nicht geklappt haben. */
    fun missedWords(tasks: List<DailyTask>, results: Map<Int, Boolean>): List<String> =
        tasks.indices.filter { results[it] == false && tasks[it].key.startsWith("c:w:") }
            .map { tasks[it].key.removePrefix("c:w:").substringBeforeLast(":") }.distinct()

    fun percent(results: Map<Int, Boolean>): Int = if (results.isEmpty()) 0 else results.values.count { it } * 100 / results.size
}
