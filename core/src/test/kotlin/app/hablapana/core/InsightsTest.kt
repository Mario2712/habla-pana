package app.hablapana.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class InsightsTest {
    private val lessons by lazy {
        val dir = File(System.getProperty("contentDir") ?: error("contentDir nicht gesetzt"))
        dir.listFiles { f -> f.extension == "json" }!!.sortedBy { it.name }.map { Content.parseLesson(it.readText()) }
    }

    private fun done(n: Int, day: (Int) -> Long): Progress =
        lessons.take(n).foldIndexed(Progress()) { i, p, l -> p.withWords(l.words, day(i), l).withCompleted(l.id, day(i)) }

    @Test fun `Übungsarten werden getrennt gezählt`() {
        val p = Progress().withItemResult("p:Hola", true, 100).withItemResult("p:Adiós", false, 100).withItemResult("l:Sí", true, 100)
        val k = Insights.byKind(p).associateBy { it.label }
        assertEquals(50, k.getValue("Sprechen").accuracy)
        assertEquals(100, k.getValue("Hören").accuracy)
        assertNull(k.getValue("Antworten").accuracy)
    }

    @Test fun `Wortschatz je Kapitel`() {
        var p = done(4) { 100L + it }
        val first = Insights.wordsByChapter(p, lessons).first()
        assertEquals(first.total, first.new)
        val w = lessons.first().words.first().es
        p = p.copy(cards = p.cards.mapValues { (id, c) -> if (id.startsWith("w:$w:")) c.copy(interval = 30, reps = 5) else c })
        val after = Insights.wordsByChapter(p, lessons).first()
        assertEquals(1, after.sure)
        assertEquals(first.total, after.new + after.learning + after.sure)
    }

    @Test fun `schwierigste Lektionen nach Trefferquote`() {
        var p = done(5) { 100L + it }
        val pool = DailyMix.pool(lessons.take(5))
        val l2 = pool.filter { it.lesson == 2 }.take(4)
        val l3 = pool.filter { it.lesson == 3 }.take(4)
        l2.forEach { p = p.withItemResult(it.key, false, 110) }
        l3.forEach { p = p.withItemResult(it.key, true, 110) }
        p = p.withItemResult(l3.first().key, false, 111)
        val hard = Insights.hardest(p, lessons)
        assertEquals(2, hard.first().lesson.number)
        assertEquals(listOf(2, 3), hard.map { it.lesson.number })
    }

    @Test fun `Prognose aus dem Tempo`() {
        assertNull(Insights.forecast(done(1) { 100L }, lessons, 100))
        // acht Lektionen in den letzten vier Wochen: zwei pro Woche
        val p = done(8) { 80L + it * 3 }
        val f = Insights.forecast(p, lessons, 106)!!
        assertEquals(2.0, f.perWeek, 0.01)
        assertEquals(lessons.count { !it.isToolbox } - 8, f.courseLeft)
        assertTrue(f.courseDay!! > 106 && f.chapterDay!! <= f.courseDay!!)
        assertEquals(lessons[8].chapter, f.chapter)
    }
}
