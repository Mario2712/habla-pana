package app.hablapana.core

import kotlinx.serialization.Serializable

/** Sicherungsdatei: der Lernstand mit Kennung, damit keine fremde Datei ihn überschreibt. */
@Serializable
data class BackupFile(
    val app: String = Backup.APP,
    val version: Int = 1,
    /** Tag der Sicherung (Epoch-Day) */
    val exported: Long,
    val progress: Progress,
)

object Backup {
    const val APP = "habla-pana"

    fun write(progress: Progress, today: Long): String =
        Content.json.encodeToString(BackupFile.serializer(), BackupFile(exported = today, progress = progress.copy(lastBackup = today)))

    /** Liest eine Sicherung; wirft [IllegalArgumentException] mit einer Meldung auf Deutsch, wenn die Datei nicht passt. */
    fun read(text: String): BackupFile {
        val file = runCatching { Content.json.decodeFromString(BackupFile.serializer(), text) }
            .getOrElse { throw IllegalArgumentException("Das ist keine Sicherung von Habla Pana.") }
        require(file.app == APP) { "Das ist keine Sicherung von Habla Pana." }
        require(file.version <= 1) { "Diese Sicherung stammt von einer neueren App-Version. Bitte zuerst die App aktualisieren." }
        return file
    }

    /** Kurze Beschreibung für die Rückfrage vor dem Wiederherstellen. */
    fun summary(p: Progress): String =
        "${p.completed.size} Lektionen abgeschlossen, ${p.totalMinutes} Minuten gelernt, ${p.cards.size} Karten im Wiederholungsstapel"
}

/** Text der täglichen Erinnerung; null, wenn heute schon gelernt wurde. */
object Reminders {
    fun message(progress: Progress, lessons: List<Lesson>, today: Long): Pair<String, String>? {
        if (progress.minutesOn(today) >= 1 || progress.dailyDone == today) return null
        val due = progress.dueItems(today) + progress.cardStats(today).due
        val current = lessons.firstOrNull { !progress.isCompleted(it.id) }
        val streak = progress.streak(today)
        val title = if (streak >= 2) "${Language.current.phrases.hello} Halte deine Serie: $streak Tage 🔥" else "${Language.current.phrases.hello} Zeit für ein bisschen ${Language.current.name}"
        val text = when {
            progress.completed.isNotEmpty() && due > 0 -> "Dein täglicher Mix wartet · $due ${if (due == 1) "Aufgabe" else "Aufgaben"} fällig"
            current != null -> "${current.label} wartet: ${current.title} · ${progress.minutesFor(current, lessons)} Min"
            else -> "Dein täglicher Mix wartet · etwa 10 Minuten"
        }
        return title to text
    }
}
