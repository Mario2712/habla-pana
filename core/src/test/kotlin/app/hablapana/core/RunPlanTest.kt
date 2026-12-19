package app.hablapana.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.random.Random

class RunPlanTest {
    private val lessons by lazy {
        val dir = File(System.getProperty("contentDir") ?: error("contentDir nicht gesetzt"))
        dir.listFiles { f -> f.extension == "json" }!!.sortedBy { it.name }.map { Content.parseLesson(it.readText()) }
    }

    @Test fun `liefert die gewünschte Anzahl verschiedener, kurzer Sätze`() {
        val items = RunPlan.items(lessons.take(5), 40, Random(7))
        assertEquals(40, items.size)
        assertEquals(40, items.map { it.es }.toSet().size)
        assertTrue(items.all { it.es.split(" ").size <= 12 && it.de.isNotBlank() })
    }

    @Test fun `funktioniert auch mit einer einzelnen Lektion`() {
        val items = RunPlan.items(lessons.take(1), 20, Random(1))
        assertTrue(items.size in 15..20)
    }

    @Test fun `Pausen wachsen mit der Satzlänge und dem Faktor`() {
        assertTrue(RunPlan.pauseMillis("Hola.") < RunPlan.pauseMillis("Quiero un café con leche, por favor."))
        assertTrue(RunPlan.pauseMillis("Hola.", 1.4f) > RunPlan.pauseMillis("Hola.", 1f))
        assertEquals(80, RunPlan.itemsForMinutes(20))
    }

    @Test fun `schwierige Wörter kommen mit Beispielsatz, leichte nicht`() {
        val hard = Card("w:tengo:es", "tengo", "ich habe", Lang.ES, ease = 2.1, lapses = 1, example = "Tengo un hermano.", exampleDe = "Ich habe einen Bruder.")
        val hardNoExample = Card("w:pana:de", "Kumpel", "pana", Lang.DE, ease = 2.35)
        val easy = Card("w:hola:es", "hola", "hallo", Lang.ES, ease = 2.6, reps = 3)
        val items = RunPlan.hardItems(listOf(easy, hardNoExample, hard))
        assertEquals(listOf(RunItem("Ich habe einen Bruder.", "Tengo un hermano."), RunItem("Kumpel", "pana")), items)
    }

    @Test fun `beide Richtungen derselben Vokabel ergeben nur einen Satz`() {
        val a = Card("w:tengo:es", "tengo", "ich habe", Lang.ES, ease = 2.1, example = "Tengo un hermano.", exampleDe = "Ich habe einen Bruder.")
        val b = a.copy(id = "w:tengo:de", front = "ich habe", back = "tengo", frontLang = Lang.DE)
        assertEquals(1, RunPlan.hardItems(listOf(a, b)).size)
    }
}
