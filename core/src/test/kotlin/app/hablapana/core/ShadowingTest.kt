package app.hablapana.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.random.Random

class ShadowingTest {
    private val lessons by lazy {
        val dir = File(System.getProperty("contentDir") ?: error("contentDir nicht gesetzt"))
        dir.listFiles { f -> f.extension == "json" }!!.sortedBy { it.name }.map { Content.parseLesson(it.readText()) }
    }

    @Test fun `erkennt Wort für Wort, ohne Akzente und Satzzeichen`() {
        val r = Shadowing.compare("¿Me trae la cuenta, por favor?", listOf("me trae la cuenta por favor"))
        assertEquals(100, Shadowing.score(r))
        val partial = Shadowing.compare("Quiero un café con leche.", listOf("quiero un café"))
        assertEquals(listOf(true, true, true, false, false), partial.map { it.heard })
        assertEquals(60, Shadowing.score(partial))
    }

    @Test fun `die beste Erkennungs-Alternative zählt`() {
        val r = Shadowing.compare("Vivo en Viena.", listOf("vino en viena", "vivo en viena"))
        assertEquals(100, Shadowing.score(r))
    }

    @Test fun `eine Runde hat zehn verschiedene Sätze passender Länge`() {
        val round = Shadowing.pick(lessons.take(12), Random(4))
        assertEquals(Shadowing.ROUND, round.size)
        assertEquals(round.size, round.map { it.es }.toSet().size)
        assertTrue(round.all { it.es.split(" ").size in 4..12 })
    }
}
