package app.hablapana.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressTest {
    private val today = 20_000L

    @Test fun `Serie zählt aufeinanderfolgende Tage`() {
        val p = Progress(studySeconds = mapOf(today to 600L, today - 1 to 300L, today - 2 to 900L, today - 4 to 600L))
        assertEquals(3, p.streak(today))
    }

    @Test fun `Serie bleibt bestehen, wenn heute noch nicht gelernt wurde`() {
        val p = Progress(studySeconds = mapOf(today - 1 to 300L, today - 2 to 900L))
        assertEquals(2, p.streak(today))
    }

    @Test fun `weniger als eine Minute zählt nicht`() {
        assertEquals(0, Progress(studySeconds = mapOf(today to 30L)).streak(today))
    }

    @Test fun `Lektionen werden der Reihe nach freigeschaltet`() {
        val lessons = listOf(lesson("l01", 1), lesson("l02", 2))
        val p = Progress()
        assertTrue(p.isUnlocked(lessons, 0))
        assertFalse(p.isUnlocked(lessons, 1))
        assertTrue(p.withCompleted("l01", today).isUnlocked(lessons, 1))
        assertTrue(p.copy(settings = Settings(unlockAll = true)).isUnlocked(lessons, 1))
    }

    @Test fun `Vokabeln werden nur einmal hinzugefügt`() {
        val words = listOf(Word("hola", "hallo"))
        val p = Progress().withWords(words, today)
        val reviewed = p.withReview(p.cards.values.first(), Grade.GOOD, today)
        val again = reviewed.withWords(words, today + 3)
        assertEquals(2, again.cards.size)
        assertEquals(reviewed.cards, again.cards)
    }

    @Test fun `Fortschritt übersteht Speichern und Laden`() {
        val p = Progress(studySeconds = mapOf(today to 120L)).withWords(listOf(Word("pana", "Kumpel")), today)
            .withPosition("l01", 5)
        val text = Content.json.encodeToString(Progress.serializer(), p)
        assertEquals(p, Content.json.decodeFromString(Progress.serializer(), text))
    }

    private fun lesson(id: String, n: Int) = Lesson(id, n, "T$n", steps = listOf(Step.Section("x")))
}
