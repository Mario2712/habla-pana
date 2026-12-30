package app.hablapana.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.random.Random

class ChapterTestTest {
    private val lessons by lazy {
        val dir = File(System.getProperty("contentDir") ?: error("contentDir nicht gesetzt"))
        dir.listFiles { f -> f.extension == "json" }!!.sortedBy { it.name }.map { Content.parseLesson(it.readText()) }
    }

    @Test fun `neun Kapitel, jeder Test ist ausführlich und deckt alle Lektionen ab`() {
        val chapters = ChapterTests.chapters(lessons)
        assertEquals(9, chapters.size)
        chapters.forEachIndexed { i, (name, ls) ->
            val earlier = chapters.take(i).flatMap { it.second }
            val test = ChapterTests.build(ls, earlier, Random(1))
            val scored = test.filter { ChapterTests.isScored(it) }
            val parts = test.count { it.step is Step.Section }
            assertEquals(name, if (i == 0) 5 else 6, parts)
            assertTrue("$name: ${scored.size}", scored.size >= if (i == 0) 34 else 43)
            assertTrue(name, ls.map { it.number }.toSet().all { n -> scored.any { it.lesson == n } })
            assertEquals(name, test.size, test.map { it.key }.toSet().size)
            assertTrue(name, test.first().step is Step.Section)
            val problems = scored.flatMap { Content.checkStep(it.step, "$name ${it.key}") }
            assertTrue(problems.joinToString("\n"), problems.isEmpty())
            if (i > 0) assertTrue(name, scored.filter { it.part == "rueckblick" }.all { t -> earlier.any { it.number == t.lesson } })
        }
    }

    @Test fun `Auswertung je Lektion, je Teil und verpasste Wörter`() {
        val chapters = ChapterTests.chapters(lessons)
        val ls = chapters[1].second
        val test = ChapterTests.build(ls, chapters[0].second, Random(2))
        val results = test.indices.filter { ChapterTests.isScored(test[it]) }.associateWith { it % 3 != 0 }
        val by = ChapterTests.byLesson(test, results, ls.map { it.number }.toSet())
        assertTrue(by.keys.all { n -> ls.any { it.number == n } })
        val parts = ChapterTests.byPart(test, results)
        assertEquals(results.size, parts.sumOf { it.second.second })
        assertEquals(results.values.count { it }, parts.sumOf { it.second.first })
        assertTrue(ChapterTests.percent(results) in 60..70)
        ChapterTests.missedWords(test, results).forEach { w -> assertTrue(w, (ls + chapters[0].second).flatMap { it.words }.any { it.es == w }) }
    }
}
