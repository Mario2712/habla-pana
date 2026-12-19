package app.hablapana.core

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ReportTest {
    private val lessons by lazy {
        val dir = File(System.getProperty("contentDir") ?: error("contentDir nicht gesetzt"))
        dir.listFiles { f -> f.extension == "json" }!!.sortedBy { it.name }.map { Content.parseLesson(it.readText()) }
    }

    @Test fun `jeder Schritt lässt sich beschreiben`() {
        lessons.flatMap { it.steps + it.exercises }.forEach { step ->
            val (es, de) = Reports.describe(step)
            assertTrue("$step", es.isNotBlank() || de.isNotBlank())
        }
    }

    @Test fun `Meldungen werden lesbar als Text ausgegeben`() {
        val text = Reports.asText(listOf(Report(1, "Lektion 3, Schritt 12", "Quiero un marrón.", "Ich möchte einen Marrón.", Reports.REASONS[0], "sagt man so?")))
        assertTrue(text, text.contains("Lektion 3, Schritt 12") && text.contains("ES: Quiero un marrón.") && text.contains("Notiz: sagt man so?"))
    }
}
