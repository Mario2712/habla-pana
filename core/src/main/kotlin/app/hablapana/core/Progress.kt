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
    /** Lauf-Modus: Dauer in Minuten, Pausenfaktor (0.7 / 1.0 / 1.4), Lösung zweimal */
    val runMinutes: Int = 20,
    val runPause: Float = 1.0f,
    val runRepeat: Boolean = true,
    /** Lauf-Modus: schwierige Wörter am Ende, Zwischenansagen alle 10 Sätze */
    val runHardWords: Boolean = true,
    val runAnnounce: Boolean = true,
    /** Lauf-Modus: ganze Lektion als Hörlektion (true) oder gemischtes Satztraining */
    val runEpisode: Boolean = true,
    /** Sprechübungen: Lösung zuerst nur hören, Text erst auf Antippen */
    val listenFirst: Boolean = false,
    /** Tägliche Erinnerung und ihre Uhrzeit in Minuten nach Mitternacht */
    val reminder: Boolean = false,
    val reminderMinute: Int = 18 * 60,
    /** Leise-Modus: Sprechübungen ohne Mikrofon, mit Selbstbewertung */
    val quiet: Boolean = false,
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
    /** Täglicher Mix: Lernstand je Aufgabe und Tag, an dem er zuletzt fertig wurde */
    val items: Map<String, ItemStat> = emptyMap(),
    val dailyDone: Long = -1,
    /** Szene → Tag, an dem sie zuletzt zu Ende gespielt wurde */
    val scenes: Map<String, Long> = emptyMap(),
    /** Geschichte → Tag, an dem sie zuletzt gehört wurde */
    val stories: Map<String, Long> = emptyMap(),
    /** Grammatikecke: Thema → bestes Ergebnis im Kurztest (richtige von 5) */
    val grammar: Map<String, Int> = emptyMap(),
    /** Kapitel → bestes Ergebnis im Kapiteltest in Prozent */
    val chapterTests: Map<String, Int> = emptyMap(),
    /** Lektion → tatsächlich darin verbrachte Zeit in Sekunden */
    val lessonSeconds: Map<String, Long> = emptyMap(),
    /** Sprechübung (spanischer Satz) → Versuche, für die automatische Liste der Problemstellen */
    val attempts: Map<String, Attempts> = emptyMap(),
    /** Gemeldete Stellen („Stimmt nicht“) */
    val reports: List<Report> = emptyList(),
    /** Im Leise-Modus geübte Aufgaben (Schlüssel des täglichen Mix); kommen bald laut im Mix dran */
    val quiet: Set<String> = emptySet(),
    /** Tag der letzten Sicherung (-1 = noch nie) */
    val lastBackup: Long = -1,
) {
    fun withAttempt(es: String, de: String, verdict: AnswerMatcher.Verdict, heard: String): Progress {
        val old = attempts[es] ?: Attempts(es, de)
        val next = when (verdict) {
            AnswerMatcher.Verdict.CORRECT -> old.copy(right = old.right + 1)
            AnswerMatcher.Verdict.ALMOST -> old.copy(almost = old.almost + 1, heard = (old.heard + heard).takeLast(3))
            AnswerMatcher.Verdict.WRONG -> old.copy(wrong = old.wrong + 1, heard = (old.heard + heard).takeLast(3))
        }
        return copy(attempts = attempts + (es to next))
    }

    fun withLessonTime(lessonId: String, seconds: Long): Progress {
        if (seconds <= 0) return this
        val capped = seconds.coerceAtMost(90 * 60)
        return copy(lessonSeconds = lessonSeconds + (lessonId to (lessonSeconds[lessonId] ?: 0) + capped))
    }

    /**
     * Dein Tempo im Vergleich zur Schätzung, aus abgeschlossenen Lektionen mit gemessener Zeit
     * (ab zwei Lektionen, Ausreißer ausgenommen). 1.0 = wie geschätzt.
     */
    fun pace(lessons: List<Lesson>): Double {
        val pairs = lessons.filter { isCompleted(it.id) }.mapNotNull { l ->
            val actual = lessonSeconds[l.id] ?: return@mapNotNull null
            val ratio = actual.toDouble() / l.estimatedSeconds
            if (actual >= 180 && ratio in 0.3..3.0) actual to l.estimatedSeconds else null
        }
        if (pairs.size < 2) return 1.0
        return (pairs.sumOf { it.first }.toDouble() / pairs.sumOf { it.second }).coerceIn(0.6, 2.0)
    }

    /** Erwartete Dauer einer Lektion in Minuten, angepasst an dein Tempo. */
    fun minutesFor(lesson: Lesson, lessons: List<Lesson>): Int =
        (lesson.estimatedSeconds * pace(lessons) / 60).let { kotlin.math.round(it).toInt() }.coerceAtLeast(1)

    /** Höchste abgeschlossene Hauptlektion (für Trainer und Grammatikecke); die letzte, wenn alles freigeschaltet ist */
    fun reachedLesson(lessons: List<Lesson>): Int =
        if (settings.unlockAll) lessons.filter { !it.isToolbox }.maxOfOrNull { it.number } ?: LAST_LESSON else lessons.filter { isCompleted(it.id) && !it.isToolbox }.maxOfOrNull { it.number } ?: 0

    /** Sicherung empfohlen: schon etwas gelernt und seit 30 Tagen (oder nie) gesichert */
    fun backupDue(today: Long): Boolean = completed.size >= 2 && (lastBackup < 0 || today - lastBackup >= 30)

    /** Werkzeugkasten-Lektionen sind nach der angegebenen Lektion freigeschaltet. */
    fun isToolboxUnlocked(lesson: Lesson, lessons: List<Lesson>): Boolean =
        settings.unlockAll || lessons.getOrNull(lesson.after - 1)?.let { isCompleted(it.id) } == true

    /** Geschichten sind nach der angegebenen Lektion freigeschaltet. */
    fun isStoryUnlocked(story: Story, lessons: List<Lesson>): Boolean =
        settings.unlockAll || lessons.getOrNull(story.after - 1)?.let { isCompleted(it.id) } == true

    /** Szenen sind nach der angegebenen Lektion freigeschaltet. */
    fun isSceneUnlocked(scene: Scene, lessons: List<Lesson>): Boolean =
        settings.unlockAll || lessons.getOrNull(scene.after - 1)?.let { isCompleted(it.id) } == true

    /** Laut im Mix geübt: Lernstand fortschreiben, die Aufgabe ist nicht mehr „nur leise geübt“. */
    fun withItemResult(key: String, ok: Boolean, today: Long): Progress =
        copy(items = items + (key to (items[key] ?: ItemStat()).after(ok, today)), quiet = quiet - key)

    /**
     * Im Leise-Modus geübt: Die Aufgabe kommt morgen laut im Mix dran. Gewusst und fast lassen das Fach stehen
     * (fast: zurück auf Anfang, ohne Fehler), nicht gewusst zählt wie ein Fehler.
     */
    fun withQuietResult(key: String, rating: SelfRating, today: Long): Progress {
        val old = items[key] ?: ItemStat()
        val stat = when (rating) {
            SelfRating.KNEW -> old.copy(due = today + 1, seen = old.seen + 1)
            SelfRating.ALMOST -> old.copy(box = 0, due = today + 1, seen = old.seen + 1)
            SelfRating.MISSED -> old.after(false, today)
        }
        return copy(items = items + (key to stat), quiet = quiet + key)
    }

    /** Aufgaben im täglichen Mix, die heute dran sind */
    fun dueItems(today: Long): Int = items.values.count { it.due <= today }

    fun isCompleted(lessonId: String) = lessonId in completed

    fun isUnlocked(lessons: List<Lesson>, index: Int): Boolean =
        settings.unlockAll || index == 0 || lessons.getOrNull(index - 1)?.let { isCompleted(it.id) } == true

    fun dueCards(today: Long): List<Card> =
        cards.values.filter { it.due <= today }.sortedWith(compareBy({ it.due }, { it.id }))

    /**
     * Fügt Vokabeln als Karten hinzu (nur neue). Mit [lesson] bekommt jede Karte einen Beispielsatz;
     * bestehende Karten ohne Beispiel werden ergänzt, ihr Lernstand bleibt erhalten.
     */
    fun withWords(words: List<Word>, today: Long, lesson: Lesson? = null): Progress {
        val merged = cards.toMutableMap()
        for (w in words) {
            for (c in Scheduler.cardsFor(w, today, lesson?.exampleFor(w))) {
                val old = merged[c.id]
                merged[c.id] = when {
                    old == null -> c
                    old.example == null && c.example != null -> old.copy(example = c.example, exampleDe = c.exampleDe)
                    else -> old
                }
            }
        }
        return copy(cards = merged)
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

/** Selbstbewertung im Leise-Modus. */
enum class SelfRating { KNEW, ALMOST, MISSED }
