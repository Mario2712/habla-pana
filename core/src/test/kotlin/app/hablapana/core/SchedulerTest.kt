package app.hablapana.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SchedulerTest {
    private val today = 20_000L
    private val card = Scheduler.cardsFor(Word("hola", "hallo"), today).first()

    @Test fun `gute Antworten verlängern den Abstand`() {
        val c1 = Scheduler.review(card, Grade.GOOD, today)
        assertEquals(1, c1.interval)
        val c2 = Scheduler.review(c1, Grade.GOOD, today + 1)
        assertEquals(3, c2.interval)
        val c3 = Scheduler.review(c2, Grade.GOOD, today + 4)
        assertTrue(c3.interval > c2.interval)
        assertEquals(today + 4 + c3.interval, c3.due)
    }

    @Test fun `nochmal setzt zurück und bleibt heute fällig`() {
        val learned = Scheduler.review(Scheduler.review(card, Grade.GOOD, today), Grade.GOOD, today + 1)
        val again = Scheduler.review(learned, Grade.AGAIN, today + 4)
        assertEquals(0, again.reps)
        assertEquals(today + 4, again.due)
        assertEquals(1, again.lapses)
        assertTrue(again.ease < learned.ease)
    }

    @Test fun `ease sinkt nie unter das Minimum`() {
        var c = card
        repeat(20) { c = Scheduler.review(c, Grade.AGAIN, today) }
        assertEquals(Scheduler.MIN_EASE, c.ease, 0.0001)
    }

    @Test fun `jede Vokabel ergibt zwei Richtungen`() {
        val cards = Scheduler.cardsFor(Word("arepa", "Arepa"), today)
        assertEquals(listOf(Lang.ES, Lang.DE), cards.map { it.frontLang })
    }
}
