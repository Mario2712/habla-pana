package app.hablapana.core

import org.junit.Assert.assertEquals
import org.junit.Test

class AnswerMatcherTest {
    @Test fun `normalisiert Akzente, Satzzeichen und Großschreibung`() {
        assertEquals("como estas", AnswerMatcher.normalize("¿Cómo estás?"))
        assertEquals("epa pana", AnswerMatcher.normalize("¡Epa, pana!"))
    }

    @Test fun `exakte Antwort ohne Satzzeichen ist richtig`() {
        val r = AnswerMatcher.check(listOf("como estas"), listOf("¿Cómo estás?"))
        assertEquals(AnswerMatcher.Verdict.CORRECT, r.verdict)
    }

    @Test fun `kleiner Erkennungsfehler ist noch richtig`() {
        val r = AnswerMatcher.check(listOf("quiero una arepa de queso por favo"), listOf("Quiero una arepa de queso, por favor."))
        assertEquals(AnswerMatcher.Verdict.CORRECT, r.verdict)
    }

    @Test fun `halb richtig ist fast`() {
        val r = AnswerMatcher.check(listOf("quiero una arepa"), listOf("Quiero una arepa de queso."))
        assertEquals(AnswerMatcher.Verdict.ALMOST, r.verdict)
    }

    @Test fun `etwas anderes ist falsch`() {
        val r = AnswerMatcher.check(listOf("buenas noches"), listOf("Quiero un café."))
        assertEquals(AnswerMatcher.Verdict.WRONG, r.verdict)
    }

    @Test fun `nimmt die beste Alternative der Erkennung und der Lösungen`() {
        val r = AnswerMatcher.check(listOf("hola que tal", "epa que mas"), listOf("¡Epa! ¿Qué más?", "¿Qué más?"))
        assertEquals(AnswerMatcher.Verdict.CORRECT, r.verdict)
        assertEquals("epa que mas", r.heard)
    }

    @Test fun `nichts gehört ist falsch`() {
        assertEquals(AnswerMatcher.Verdict.WRONG, AnswerMatcher.check(emptyList(), listOf("Hola")).verdict)
    }
}
