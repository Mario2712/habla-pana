package app.hablapana.core

import kotlinx.serialization.Serializable

@Serializable
data class Settings(
    /** Sprechtempo Spanisch, 1.0 = normal */
    val speechRate: Float = 0.9f,
    /** Sprechtempo Deutsch (Erklärungen, Übungssätze) */
    val germanRate: Float = 1.0f,
    /** Gewählte Stimmen (Name der Android-Stimme); null = automatisch */
    val germanVoice: String? = null,
    val spanishVoice: String? = null,
    val autoPlay: Boolean = true,
    val showTranslations: Boolean = false,
    val unlockAll: Boolean = false,
)

/** Der gesamte Lernstand; wird als JSON-Datei auf dem Gerät gespeichert. */
@Serializable
data class Progress(
    /** Lektion → Tag des Abschlusses */
    val completed: Map<String, Long> = emptyMap(),
    /** Lektion → Schritt, bei dem weitergemacht wird */
    val position: Map<String, Int> = emptyMap(),
    val cards: Map<String, Card> = emptyMap(),
    /** Tag → Lernzeit in Sekunden */
    val studySeconds: Map<Long, Long> = emptyMap(),
    val settings: Settings = Settings(),
) {
    fun isCompleted(lessonId: String) = lessonId in completed

    fun isUnlocked(lessons: List<Lesson>, index: Int): Boolean =
        settings.unlockAll || index == 0 || lessons.getOrNull(index - 1)?.let { isCompleted(it.id) } == true

    fun dueCards(today: Long): List<Card> =
        cards.values.filter { it.due <= today }.sortedWith(compareBy({ it.due }, { it.id }))

    fun withWords(words: List<Word>, today: Long): Progress {
        val added = words.flatMap { Scheduler.cardsFor(it, today) }.filter { it.id !in cards }
        return copy(cards = cards + added.associateBy { it.id })
    }

    fun withReview(card: Card, grade: Grade, today: Long): Progress =
        copy(cards = cards + (card.id to Scheduler.review(card, grade, today)))

    fun withStudyTime(today: Long, seconds: Long): Progress {
        if (seconds <= 0) return this
        val capped = seconds.coerceAtMost(3 * 60 * 60)
        return copy(studySeconds = studySeconds + (today to (studySeconds[today] ?: 0) + capped))
    }

    fun withPosition(lessonId: String, step: Int) = copy(position = position + (lessonId to step))

    fun withCompleted(lessonId: String, today: Long) =
        copy(completed = completed + (lessonId to today), position = position - lessonId)

    /** Tage in Folge mit Lernzeit; zählt auch, wenn heute noch nicht gelernt wurde. */
    fun streak(today: Long): Int {
        val days = studySeconds.filterValues { it >= 60 }.keys
        var day = if (today in days) today else today - 1
        var n = 0
        while (day in days) { n++; day-- }
        return n
    }

    fun minutesOn(day: Long): Int = ((studySeconds[day] ?: 0) / 60).toInt()

    val totalMinutes: Int get() = (studySeconds.values.sum() / 60).toInt()

    fun cardStats(today: Long): CardStats {
        val all = cards.values
        return CardStats(
            total = all.size,
            due = all.count { it.due <= today },
            learned = all.count { it.interval >= 21 },
        )
    }
}

data class CardStats(val total: Int, val due: Int, val learned: Int)
