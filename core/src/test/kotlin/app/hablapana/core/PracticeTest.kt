package app.hablapana.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.random.Random

class PracticeTest {
    private val lessons by lazy {
        val dir = File(System.getProperty("contentDir") ?: error("contentDir nicht gesetzt"))
        dir.listFiles { f -> f.extension == "json" }!!.sortedBy { it.name }.map { Content.parseLesson(it.readText()) }
    }

    @Test fun `Diktat liefert zehn Hörsätze mit Ablenkwörtern`() {
        val round = Dictation.pick(lessons.take(8), Random(2))
        assertEquals(Dictation.ROUND, round.size)
        assertTrue(round.all { it.listen && it.extra.size == 2 && Exercises.tiles(it.es, emptySet()).size in 3..9 })
        assertTrue(round.all { b -> b.extra.none { e -> Exercises.tiles(b.es, emptySet()).any { it.equals(e, ignoreCase = true) } } })
    }

    @Test fun `Sprechproben passen zu den Kapitelenden`() {
        assertEquals(listOf(4, 9, 13, 20, 25, 30, 35, 40, 48), SpeakingTests.prompts.map { it.after })
        val chapterEnds = lessons.zipWithNext().filter { (a, b) -> a.chapter != b.chapter }.map { it.first.number } + lessons.last().number
        assertEquals(chapterEnds, SpeakingTests.prompts.map { it.after })
    }

    @Test fun `Statistik zählt Serien, Wochen und Mix`() {
        val p = Progress(
            completed = mapOf("l01" to 95L),
            studySeconds = mapOf(90L to 600L, 91L to 600L, 92L to 600L, 98L to 1200L, 99L to 300L, 100L to 60L),
            items = mapOf("a" to ItemStat(box = 0, seen = 3, wrong = 2), "b" to ItemStat(box = 3, seen = 4, wrong = 0)),
        )
        val s = Statistics.compute(p, lessons, emptyList(), 2, 1, 100)
        assertEquals(3, s.longestStreak)
        assertEquals(3, s.streak)
        assertEquals(6, s.daysLearned)
        assertEquals(8, s.weeks.size)
        assertEquals(26, s.weeks.last())
        assertEquals(30, s.weeks[6])
        assertEquals(1, s.lessonsDone)
        assertEquals(71, s.mixAccuracy)
        assertEquals(listOf(1, 0, 0, 1, 0, 0, 0), s.boxes)
        assertNull(Statistics.compute(Progress(), lessons, emptyList(), 0, 0, 100).mixAccuracy)
    }
}
