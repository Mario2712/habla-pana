package app.hablapana.core

import kotlin.random.Random

/**
 * Kapiteltest: 15 gemischte Aufgaben aus allen Lektionen eines Kapitels, gleichmäßig verteilt.
 * Die Ergebnisse fließen in die Lernkartei des täglichen Mixes ein.
 */
object ChapterTests {
    const val SIZE = 15

    /** Kapitel der Hauptlektionen in Reihenfolge, mit ihren Lektionen. */
    fun chapters(lessons: List<Lesson>): List<Pair<String, List<Lesson>>> =
        lessons.filter { !it.isToolbox && it.chapter.isNotBlank() }.groupBy { it.chapter }.toList()

    fun isUnlocked(chapterLessons: List<Lesson>, progress: Progress): Boolean =
        progress.settings.unlockAll || chapterLessons.all { progress.isCompleted(it.id) }

    fun build(chapterLessons: List<Lesson>, random: Random = Random.Default, size: Int = SIZE): List<DailyTask> {
        val byLesson = DailyMix.pool(chapterLessons).groupBy { it.lesson }.mapValues { it.value.shuffled(random).toMutableList() }
        val order = byLesson.keys.sorted()
        val picked = mutableListOf<DailyTask>()
        // Reihum aus jeder Lektion, damit das ganze Kapitel vorkommt
        while (picked.size < size && byLesson.values.any { it.isNotEmpty() }) {
            for (l in order) {
                val list = byLesson.getValue(l)
                if (list.isNotEmpty() && picked.size < size) picked += list.removeAt(0)
            }
        }
        // Jede vierte Satz-Aufgabe als Diktat: andere Übungsart, gleicher Lernstand
        val words = picked.mapNotNull { (it.step as? Step.Practice)?.es }.flatMap { Exercises.tiles(it, emptySet()) }.distinct()
        return picked.mapIndexed { i, t ->
            val p = t.step as? Step.Practice
            if (p != null && i % 4 == 2 && Exercises.tiles(p.es, emptySet()).size in 3..9) {
                val own = Exercises.tiles(p.es, emptySet()).map { it.lowercase() }.toSet()
                t.copy(step = Step.Build(p.de, p.es, words.filter { it.lowercase() !in own }.shuffled(random).take(2), listen = true))
            } else t
        }.shuffled(random)
    }

    /** Ergebnis je Lektion: Lektionsnummer → (richtig, gesamt). */
    fun byLesson(tasks: List<DailyTask>, results: Map<Int, Boolean>): Map<Int, Pair<Int, Int>> =
        tasks.indices.filter { it in results }.groupBy { tasks[it].lesson }
            .mapValues { (_, idx) -> idx.count { results[it] == true } to idx.size }.toSortedMap()

    fun percent(results: Map<Int, Boolean>): Int = if (results.isEmpty()) 0 else results.values.count { it } * 100 / results.size
}
