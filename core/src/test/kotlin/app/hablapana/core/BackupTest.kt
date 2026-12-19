package app.hablapana.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class BackupTest {
    private val progress = Progress(
        completed = mapOf("l01" to 100L, "l02" to 101L),
        studySeconds = mapOf(100L to 900L, 101L to 1200L),
        items = mapOf("p:Hola." to ItemStat(box = 2, due = 105)),
        settings = Settings(speechRate = 0.8f, reminder = true, reminderMinute = 7 * 60),
    )

    @Test fun `Sicherung und Wiederherstellung ergeben denselben Lernstand`() {
        val file = Backup.read(Backup.write(progress, 120))
        assertEquals(120L, file.exported)
        assertEquals(progress.copy(lastBackup = 120), file.progress)
    }

    @Test fun `fremde Dateien werden abgelehnt`() {
        for (text in listOf("{}", "hallo", """{"app":"andere-app","exported":1,"progress":{}}""")) {
            try {
                Backup.read(text); fail("„$text“ hätte abgelehnt werden müssen")
            } catch (e: IllegalArgumentException) {
                assertTrue(e.message!!.contains("Habla Pana"))
            }
        }
    }

    @Test fun `Sicherung wird nach 30 Tagen empfohlen`() {
        assertTrue(progress.backupDue(120))
        assertTrue(!progress.copy(lastBackup = 100).backupDue(120))
        assertTrue(progress.copy(lastBackup = 90).backupDue(120))
    }

    @Test fun `Erinnerung nur, wenn heute noch nicht gelernt wurde`() {
        val lessons = listOf(Lesson(id = "l01", number = 1, title = "¡Hola!", steps = emptyList()),
            Lesson(id = "l02", number = 2, title = "¿De dónde eres?", steps = emptyList()),
            Lesson(id = "l03", number = 3, title = "Un café", steps = emptyList()))
        assertNull(Reminders.message(progress, lessons, 101))
        val (title, text) = Reminders.message(progress, lessons, 105)!!
        assertTrue(title.isNotBlank())
        assertTrue(text, text.contains("fällig"))
        val fresh = Reminders.message(Progress(), lessons, 105)!!
        assertTrue(fresh.second, fresh.second.contains("Lektion 1"))
    }
}
