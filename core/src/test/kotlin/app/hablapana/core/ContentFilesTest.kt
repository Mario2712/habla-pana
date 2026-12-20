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

    @Test fun `Beispiele bestehen die eigene Bewertung der App`() {
        val all = lessons + dir.parentFile.resolve("toolbox").listFiles { f -> f.extension == "json" }!!.map { Content.parseLesson(it.readText()) }
        val problems = all.flatMap { l ->
            (l.steps + l.exercises).flatMap { s ->
                when (s) {
                    is Step.Respond -> {
                        val ex = s.tip.substringAfter("Zum Beispiel:", "").trim()
                        if (ex.isNotEmpty() && !AnswerMatcher.acceptsResponse(listOf(ex), s.accepted)) listOf("${l.label}: Antworten-Beispiel „$ex“ wird nicht akzeptiert") else emptyList()
                    }
                    is Step.Speak -> {
                        val hit = Patterns.checked(s, listOf(s.example))
                        s.checks.indices.filter { it !in hit }.map { "${l.label}: Erzähl-mal-Beispiel erfüllt „${s.checks[it].label}“ nicht" }
                    }
                    is Step.Practice -> if (AnswerMatcher.check(listOf(s.es), s.accepted).verdict != AnswerMatcher.Verdict.CORRECT) listOf("${l.label}: Lösung „${s.es}“ wird nicht erkannt") else emptyList()
                    is Step.Transform -> if (AnswerMatcher.check(listOf(s.es), s.accepted).verdict != AnswerMatcher.Verdict.CORRECT) listOf("${l.label}: Umbau-Lösung „${s.es}“ wird nicht erkannt") else emptyList()
                    else -> emptyList()
                }
            }
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }
}
