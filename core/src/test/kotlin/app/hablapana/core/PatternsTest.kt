package app.hablapana.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class PatternsTest {
    private val order = Step.Pattern(
        title = "Bestellen",
        formula = "Quiero + Getränk + Extra",
        es = "Quiero {drink} {extra}, por favor.",
        de = "Ich möchte {drink} {extra}, bitte.",
        slots = mapOf(
            "drink" to listOf(WordPair("un café", "einen Kaffee"), WordPair("un té", "einen Tee")),
            "extra" to listOf(WordPair("con leche", "mit Milch"), WordPair("sin azúcar", "ohne Zucker")),
        ),
    )

    @Test fun `erzeugt verschiedene, passende Sätze`() {
        val s = Patterns.generate(order, Random(3), 10)
        assertEquals(4, s.size) // nur 2 × 2 Kombinationen
        assertEquals(4, s.map { it.es }.toSet().size)
        s.forEach {
            val drink = if ("café" in it.es) "Kaffee" else "Tee"
            assertTrue(it.de, drink in it.de)
            assertTrue(it.es.startsWith("Quiero un"))
        }
    }

    @Test fun `großer Anfangsbuchstabe auch nach Fragezeichen`() {
        assertEquals("¿Mi hermano se llama Luis?", Patterns.capitalize("¿mi hermano se llama Luis?"))
        assertEquals("Mein Bruder", Patterns.capitalize("mein Bruder"))
    }

    @Test fun `Checkliste erkennt Muster im Gesagten`() {
        val speak = Step.Speak(
            "Stell dich vor", example = "",
            checks = listOf(
                Check("Name", listOf("me llamo", "soy")),
                Check("Herkunft", listOf("soy de")),
                Check("Familie", listOf("tengo")),
            ),
        )
        assertEquals(setOf(0, 1), Patterns.checked(speak, listOf("Hola, me llamo Lukas", "soy de Austria")))
        assertEquals(setOf(0, 1, 2), Patterns.checked(speak, listOf("Soy de Viena y tengo una hija")))
        assertEquals(emptySet<Int>(), Patterns.checked(speak, listOf("buenos días")))
    }

    @Test fun `Vokabeln bekommen einen Beispielsatz aus der Lektion`() {
        val lesson = Lesson(
            "t", 1, "T",
            steps = listOf(
                Step.Practice("Hallo!", "¡Hola!"),
                Step.Practice("Ich habe einen Bruder.", "Tengo un hermano."),
                Step.Vocab(listOf(Word("tengo", "ich habe"), Word("hola", "hallo"), Word("el hermano / la hermana", "Bruder / Schwester"))),
            ),
        )
        assertEquals("Tengo un hermano.", lesson.exampleFor(Word("tengo", "ich habe"))?.es)
        assertEquals(null, lesson.exampleFor(Word("hola", "hallo"))) // nur das Wort selbst ist kein Beispiel
        val p = Progress().withWords(lesson.words, 100, lesson)
        assertEquals("Tengo un hermano.", p.cards["w:tengo:es"]?.example)
        // alte Karten ohne Beispiel werden ergänzt, Lernstand bleibt
        val old = Progress().withWords(lesson.words, 100)
        val reviewed = old.withReview(old.cards.getValue("w:tengo:es"), Grade.GOOD, 100)
        val updated = reviewed.withWords(lesson.words, 101, lesson)
        assertEquals("Tengo un hermano.", updated.cards["w:tengo:es"]?.example)
        assertEquals(1, updated.cards["w:tengo:es"]?.reps)
    }
}
