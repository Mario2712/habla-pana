package app.hablapana.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Prüft die Werkzeugkasten-Lektionen: lesbar, Nummern ab 101, Regeln eingehalten. */
class ToolboxFilesTest {
    private val lessons by lazy {
        val dir = File(System.getProperty("contentDir") ?: error("contentDir nicht gesetzt")).parentFile.resolve("toolbox")
        dir.listFiles { f -> f.extension == "json" }!!.sortedBy { it.name }.map { f ->
            runCatching { Content.parseLesson(f.readText()) }
                .getOrElse { throw AssertionError("${f.name} ist fehlerhaft: ${it.message}", it) }
        }
    }

    @Test fun `Werkzeugkasten-Lektionen sind gültig und richtig eingeordnet`() {
        assertTrue(lessons.size >= 10)
        assertEquals((1..lessons.size).map { TOOLBOX_OFFSET + it }, lessons.map { it.number })
        assertTrue(lessons.all { it.isToolbox && it.after in 1..LAST_LESSON && it.label.startsWith("Werkzeugkasten") })
        val problems = lessons.flatMap { Content.validate(it) }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    @Test fun `jede Werkzeugkasten-Lektion ergibt eine Hörlektion`() {
        lessons.forEach { l ->
            val cues = Episode.build(l)
            assertTrue(l.label, cues.count { it is Cue.Prompt } >= 10)
            assertTrue(l.label, RunPlan.minutes(cues) in 3..35)
        }
    }
}
