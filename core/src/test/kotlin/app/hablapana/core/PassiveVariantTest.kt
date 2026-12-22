package app.hablapana.core

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** vosotros (Spanien) gibt es nur zum Verstehen: nie als Lösung einer Sprechaufgabe. (dieciséis, veintiséis sind Zahlen.) */
class PassiveVariantTest {
    private val dir = File(System.getProperty("contentDir") ?: error("contentDir nicht gesetzt"))
    private val lessons by lazy {
        (dir.listFiles { f -> f.extension == "json" }!!.toList() +
            dir.parentFile.resolve("toolbox").listFiles { f -> f.extension == "json" }!!.toList())
            .map { Content.parseLesson(it.readText()) }
    }
    private val vosotros = Regex("^(vosotros|vosotras|os)$|áis$|éis$")

    @Test fun `vosotros nie als Sprechaufgabe`() {
        val bad = lessons.flatMap { l ->
            l.steps.mapNotNull { s ->
                val solutions = when (s) {
                    is Step.Practice -> s.accepted
                    is Step.Transform -> listOf(s.es) + s.alt
                    else -> emptyList()
                }
                solutions.firstOrNull { sol -> sol.lowercase().split(Regex("[^\\p{L}]+")).any { w -> vosotros.containsMatchIn(w) && !w.endsWith("séis") } }
                    ?.let { "${l.id}: $it" }
            }
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    @Test fun `Regionen der Stimmen sind im Sprachpaket bekannt`() {
        val known = Language.current.regionalVoices.keys
        val used = lessons.flatMap { l ->
            l.steps.flatMap { s ->
                when (s) {
                    is Step.Listen -> listOfNotNull(s.region)
                    is Step.Explain -> s.segments.mapNotNull { it.region }
                    is Step.Dialog -> s.regions.values.toList()
                    is Step.Practice -> s.say.mapNotNull { it.region }
                    else -> emptyList()
                }
            }
        }.toSet()
        assertTrue("unbekannt: ${used - known}", (used - known).isEmpty())
        assertTrue("ES" in used)
    }
}
