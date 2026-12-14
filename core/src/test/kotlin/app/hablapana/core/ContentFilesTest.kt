package app.hablapana.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Prüft alle Lektionsdateien der App: lesbar, fortlaufend nummeriert, didaktische Regeln eingehalten. */
class ContentFilesTest {
    private val dir = File(System.getProperty("contentDir") ?: error("contentDir nicht gesetzt"))
    private val lessons by lazy {
        dir.listFiles { f -> f.extension == "json" }!!.sortedBy { it.name }.map { f ->
            runCatching { Content.parseLesson(f.readText()) }
                .getOrElse { throw AssertionError("${f.name} ist fehlerhaft: ${it.message}", it) }
        }
    }

    @Test fun `es gibt Lektionen`() {
        assertTrue("Keine Lektionen in $dir", lessons.isNotEmpty())
    }

    @Test fun `Lektionen sind fortlaufend nummeriert und eindeutig`() {
        assertEquals((1..lessons.size).toList(), lessons.map { it.number })
        assertEquals(lessons.size, lessons.map { it.id }.toSet().size)
    }

    @Test fun `Lektionen halten die Regeln ein`() {
        val problems = lessons.flatMap { Content.validate(it) }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }
}
