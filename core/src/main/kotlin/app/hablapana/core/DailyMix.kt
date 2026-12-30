package app.hablapana.core

import kotlinx.serialization.Serializable
import kotlin.random.Random

/**
 * Lernstand einer Aufgabe im täglichen Mix (Lernkartei mit Fächern):
 * richtig → ein Fach weiter, längerer Abstand; falsch → zurück in Fach 0, morgen wieder.
 */
@Serializable
data class ItemStat(val box: Int = 0, val due: Long = 0, val seen: Int = 0, val wrong: Int = 0) {
    fun after(ok: Boolean, today: Long): ItemStat {
        val nextBox = if (ok) (box + 1).coerceAtMost(INTERVALS.lastIndex) else 0
        return ItemStat(
            box = nextBox,
            due = today + if (ok) INTERVALS[nextBox] else 1,
            seen = seen + 1,
            wrong = wrong + if (ok) 0 else 1,
        )
    }

    companion object {
        /** Tage bis zur nächsten Wiederholung je Fach */
        val INTERVALS = listOf(1, 2, 4, 8, 16, 32, 60)
    }
}

/** Eine Aufgabe im täglichen Mix; [key] verbindet sie mit ihrem Lernstand. */
data class DailyTask(val key: String, val step: Step, val lesson: Int, val part: String = "")

/**
 * Täglicher Mix: Sätze, Umbau-Aufgaben, Lückentexte und Hörübungen aus allen abgeschlossenen
 * Lektionen. Fällige und oft falsche Aufgaben zuerst, dann neue aus den letzten Lektionen,
 * dann ein paar ältere zur Auffrischung.
 */
object DailyMix {
    const val SIZE = 15

    /** Alle Aufgaben, die in den Mix kommen können. */
    fun pool(lessons: List<Lesson>): List<DailyTask> = lessons.flatMap { lesson ->
        (lesson.steps + lesson.exercises).mapNotNull { step -> keyOf(step)?.let { DailyTask(it, step, lesson.number) } }
    }.distinctBy { it.key }

    /** Schlüssel einer Aufgabe im Mix, oder null, wenn sie nicht in den Mix kommt. */
    fun keyOf(step: Step): String? = when (step) {
        is Step.Practice -> if (words(step.es) in 2..12) "p:${step.es}" else null
        is Step.Transform -> "t:${step.from}→${step.es}"
        is Step.Gap -> "g:${step.es}"
        is Step.Listen -> "l:${step.es}"
        is Step.Respond -> "r:${step.prompt}"
        else -> null
    }

    fun build(
        lessons: List<Lesson>,
        stats: Map<String, ItemStat>,
        today: Long,
        random: Random = Random.Default,
        size: Int = SIZE,
        /** Nur leise geübte Aufgaben: kommen unter den fälligen zuerst, damit sie bald laut dran sind */
        quiet: Set<String> = emptySet(),
    ): List<DailyTask> {
        val pool = pool(lessons)
        if (pool.isEmpty()) return emptyList()
        val chosen = LinkedHashMap<String, DailyTask>()
        fun add(list: List<DailyTask>, n: Int) {
            list.filter { it.key !in chosen }.take(n.coerceAtLeast(0)).forEach { chosen[it.key] = it }
        }

        // 1. Fällig: am längsten überfällig und am häufigsten falsch zuerst
        val due = pool.filter { stats[it.key]?.let { s -> s.due <= today } == true }
            .sortedWith(compareBy<DailyTask>({ it.key !in quiet }, { stats.getValue(it.key).due }, { -stats.getValue(it.key).wrong }, { it.key }))
        add(due, (size * 0.6).toInt())

        // 2. Neu: aus den zuletzt gelernten Lektionen
        val fresh = pool.filter { it.key !in stats }
        val recent = lessons.map { it.number }.sortedDescending().take(3).toSet()
        val newMax = size / 3
        add(fresh.filter { it.lesson in recent }.shuffled(random), newMax)
        add(fresh.shuffled(random), newMax - chosen.values.count { it.key !in stats })

        // 3. Auffrischen: Rest auffüllen, schwache Fächer bevorzugt
        val rest = pool.filter { it.key !in chosen }
            .shuffled(random)
            .sortedBy { stats[it.key]?.box ?: 0 }
        add(due + rest, size - chosen.size)

        return vary(chosen.values.toList(), pool, random).shuffled(random)
    }

    /** Übungssätze werden ab und zu als Satzbau oder Diktat gestellt: gleicher Inhalt, andere Übungsart. */
    private fun vary(tasks: List<DailyTask>, pool: List<DailyTask>, random: Random): List<DailyTask> {
        val words = pool.mapNotNull { (it.step as? Step.Practice)?.es }
            .flatMap { Exercises.tiles(it, emptySet()) }.distinct()
        return tasks.mapIndexed { i, t ->
            val p = t.step as? Step.Practice
            if (p != null && (i % 4 == 1 || i % 4 == 3) && words(p.es) in 3..9) {
                val own = Exercises.tiles(p.es, emptySet()).map { it.lowercase() }.toSet()
                val extra = words.filter { it.lowercase() !in own }.shuffled(random).take(2)
                t.copy(step = Step.Build(p.de, p.es, extra, listen = i % 4 == 3))
            } else t
        }
    }

    private fun words(s: String) = s.split(" ").count { it.isNotBlank() }
}
