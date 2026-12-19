package app.hablapana.core

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Lauf-Modus mit echtem Inhalt: Hörlektion und Satztraining lassen sich für jede Lektion bauen. */
class RunContentTest {
    private val dir = File(System.getProperty("contentDir") ?: error("contentDir nicht gesetzt"))
    private val lessons by lazy {
        (dir.listFiles { f -> f.extension == "json" }!!.toList() +
            dir.parentFile.resolve("toolbox").listFiles { f -> f.extension == "json" }!!.toList())
            .sortedBy { it.name }.map { Content.parseLesson(it.readText()) }
    }

    @Test fun `Hörlektion für jede Lektion`() {
        val failures = lessons.mapNotNull { l ->
            runCatching { Episode.build(l) }.fold(
                { cues -> if (cues.isEmpty()) "${l.id}: leer" else null },
                { "${l.id}: ${it::class.simpleName}: ${it.message}" },
            )
        }
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }

    @Test fun `Satztraining für jede Lektion und alles gemischt`() {
        val failures = lessons.mapNotNull { l ->
            runCatching { RunPlan.cues(RunPlan.items(listOf(l), 30)) }.exceptionOrNull()?.let { "${l.id}: ${it::class.simpleName}: ${it.message}" }
        }
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
        RunPlan.cues(RunPlan.items(lessons, 60))
    }
}
