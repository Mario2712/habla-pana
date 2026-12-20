package app.hablapana.core

import kotlin.random.Random

/** Diktat: Satz hören und aus Wortkärtchen zusammensetzen. */
object Dictation {
    const val ROUND = 10

    fun pick(lessons: List<Lesson>, random: Random = Random.Default, n: Int = ROUND): List<Step.Build> {
        val pool = lessons.flatMap { l ->
            l.steps.flatMap { s ->
                when (s) {
                    is Step.Practice -> listOf(WordPair(s.es, s.de))
                    is Step.Dialog -> s.lines.map { WordPair(it.es, it.de) }
                    else -> emptyList()
                }
            }
        }.filter { Exercises.tiles(it.es, emptySet()).size in 3..9 }.distinctBy { it.es }
        val allWords = pool.flatMap { Exercises.tiles(it.es, emptySet()) }.distinct()
        return pool.shuffled(random).take(n).map { p ->
            val own = Exercises.tiles(p.es, emptySet()).map { it.lowercase() }.toSet()
            Step.Build(p.de, p.es, allWords.filter { it.lowercase() !in own }.shuffled(random).take(2), listen = true)
        }
    }
}

/** Sprechprobe: einmal pro Kapitel eine Minute frei sprechen und aufnehmen. */
data class SpeakingPrompt(val chapter: Int, val title: String, val after: Int, val task: String, val hints: List<String>)

object SpeakingTests {
    const val MAX_SECONDS = 60

    val prompts = listOf(
        SpeakingPrompt(1, "Ankommen", 4, "Stell dich vor: wie du heißt, woher du kommst, deine Familie, was du gern trinkst.",
            listOf("Me llamo …", "Soy de …", "Tengo …", "Mi esposa se llama …", "Quiero un café con …")),
        SpeakingPrompt(2, "Alltag in Acarigua", 9, "Erzähl von deinem Alltag: Arbeit, Uhrzeiten, was dir gefällt und was nicht.",
            listOf("Trabajo en …", "Me levanto a las …", "Me gusta …", "No me gusta …", "Los sábados …")),
        SpeakingPrompt(3, "Pläne und Geschichten", 13, "Was hast du gestern gemacht? Und was machst du am Wochenende?",
            listOf("Ayer fui a …", "Trabajé …", "Hablé con …", "El sábado voy a …", "Quiero …")),
        SpeakingPrompt(4, "Unterwegs", 20, "Erzähl von einer Reise: Ankunft, Unterkunft, Essen, Einkaufen.",
            listOf("Llegué a …", "Me quedé en …", "Comí …", "Compré …", "Fue …")),
        SpeakingPrompt(5, "Gut versorgt und zu Gast", 25, "Wie ist das Wetter, wie geht es dir, und erzähl von einem Besuch bei Freunden.",
            listOf("Hoy hace …", "Estoy …", "Me duele …", "Estuve en casa de …", "Me gustaría …")),
        SpeakingPrompt(6, "Erzählen", 30, "Erzähl von deiner Kindheit und dann eine kleine Geschichte, die dir passiert ist.",
            listOf("De niño vivía en …", "Siempre jugaba …", "Un día …", "Estaba en … cuando …", "De repente …")),
        SpeakingPrompt(7, "Wünsche, Rat und Feste", 35, "Gib einem Freund einen Rat, wünsch ihm etwas und erzähl von deinen Plänen fürs nächste Jahr.",
            listOf("Deberías …", "Te recomiendo …", "¡Ojalá …!", "¡Que …!", "El próximo año …")),
        SpeakingPrompt(8, "Gefühle, Natur und Abschluss", 40, "Wie hat sich dein Spanisch verändert? Was fühlst du, und was planst du?",
            listOf("Hace un año …", "Ya no …", "Todavía …", "Estoy muy …", "Algún día …")),
        SpeakingPrompt(9, "Gespräche meistern", 48, "Erzähl ein Gespräch nach: was jemand gesagt hat, wie du reagiert hast und was du tust, wenn es wieder passiert.",
            listOf("Me dijo que …", "¡No me digas!", "¿Quieres decir que …?", "Cuando …", "Se me olvidó …")),
    )

    fun isUnlocked(prompt: SpeakingPrompt, progress: Progress, lessons: List<Lesson>): Boolean =
        progress.settings.unlockAll || lessons.getOrNull(prompt.after - 1)?.let { progress.isCompleted(it.id) } == true
}

/** Zahlen für die Statistik. */
data class Stats(
    val totalMinutes: Int,
    val daysLearned: Int,
    val streak: Int,
    val longestStreak: Int,
    /** Lernminuten der letzten 8 Wochen, älteste zuerst (jede Woche endet am heutigen Wochentag) */
    val weeks: List<Int>,
    val lessonsDone: Int,
    val lessonsTotal: Int,
    val toolboxDone: Int,
    val toolboxTotal: Int,
    val scenesDone: Int,
    val storiesDone: Int,
    val cards: Int,
    val cardsLearned: Int,
    val cardsDue: Int,
    val mixSeen: Int,
    val mixWrong: Int,
    /** Aufgaben im täglichen Mix je Fach (0 = gerade falsch, 6 = sitzt sehr gut) */
    val boxes: List<Int>,
) {
    /** Trefferquote im Mix in Prozent; null, wenn noch nichts geübt */
    val mixAccuracy: Int? get() = if (mixSeen == 0) null else (mixSeen - mixWrong) * 100 / mixSeen
}

object Statistics {
    fun compute(p: Progress, lessons: List<Lesson>, toolbox: List<Lesson>, scenes: Int, stories: Int, today: Long): Stats {
        val days = p.studySeconds.filterValues { it >= 60 }.keys.sorted()
        var longest = 0
        var run = 0
        var prev = Long.MIN_VALUE
        for (d in days) {
            run = if (d == prev + 1) run + 1 else 1
            longest = maxOf(longest, run)
            prev = d
        }
        val weeks = (7 downTo 0).map { w ->
            val end = today - w * 7
            ((end - 6)..end).sumOf { p.studySeconds[it] ?: 0L }.div(60).toInt()
        }
        val card = p.cardStats(today)
        return Stats(
            totalMinutes = p.totalMinutes,
            daysLearned = days.size,
            streak = p.streak(today),
            longestStreak = longest,
            weeks = weeks,
            lessonsDone = lessons.count { p.isCompleted(it.id) },
            lessonsTotal = lessons.size,
            toolboxDone = toolbox.count { p.isCompleted(it.id) },
            toolboxTotal = toolbox.size,
            scenesDone = scenes,
            storiesDone = stories,
            cards = card.total,
            cardsLearned = card.learned,
            cardsDue = card.due,
            mixSeen = p.items.values.sumOf { it.seen },
            mixWrong = p.items.values.sumOf { it.wrong },
            boxes = (0 until ItemStat.INTERVALS.size).map { b -> p.items.values.count { it.box == b } },
        )
    }
}
