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

    @Test fun `acht Kapitel, jeder Test deckt alle Lektionen ab`() {
        val chapters = ChapterTests.chapters(lessons)
        assertEquals(8, chapters.size)
        chapters.forEach { (name, ls) ->
            val test = ChapterTests.build(ls, Random(1))
            assertEquals(name, ChapterTests.SIZE, test.size)
            assertEquals(name, ls.map { it.number }.toSet(), test.map { it.lesson }.toSet())
            assertEquals(name, test.size, test.map { it.key }.toSet().size)
        }
    }

    @Test fun `Auswertung je Lektion`() {
        val ls = ChapterTests.chapters(lessons).first().second
        val test = ChapterTests.build(ls, Random(2))
        val results = test.indices.associateWith { it % 3 != 0 }
        val by = ChapterTests.byLesson(test, results)
        assertEquals(test.size, by.values.sumOf { it.second })
        assertEquals(results.values.count { it }, by.values.sumOf { it.first })
        assertTrue(ChapterTests.percent(results) in 60..70)
    }
}
