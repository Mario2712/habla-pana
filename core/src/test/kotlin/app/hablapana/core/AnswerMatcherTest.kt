package app.hablapana.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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

    @Test fun `Ziffern der Spracherkennung werden zu Zahlwörtern`() {
        assertEquals("tengo treinta y dos anos", AnswerMatcher.normalize("Tengo 32 años"))
        assertEquals("cuesta veinte pesos", AnswerMatcher.normalize("Cuesta 20 pesos."))
        assertEquals("dieciseis", AnswerMatcher.normalize("16"))
        assertEquals(AnswerMatcher.Verdict.CORRECT, AnswerMatcher.check(listOf("tengo 35 años"), listOf("Tengo treinta y cinco años.")).verdict)
        assertEquals("cien", AnswerMatcher.numberWords(100))
    }

    @Test fun `Pronomen am Anfang, por favor und Füllwörter zählen nicht als Fehler`() {
        val ok = AnswerMatcher.Verdict.CORRECT
        assertEquals(ok, AnswerMatcher.check(listOf("yo trabajo en Viena"), listOf("Trabajo en Viena.")).verdict)
        assertEquals(ok, AnswerMatcher.check(listOf("un café"), listOf("Un café, por favor.")).verdict)
        assertEquals(ok, AnswerMatcher.check(listOf("bueno quiero una arepa por favor"), listOf("Quiero una arepa.")).verdict)
        assertEquals(ok, AnswerMatcher.check(listOf("sí me gusta"), listOf("Me gusta.")).verdict)
        assertTrue(AnswerMatcher.check(listOf("trabajo en Viena"), listOf("No trabajo en Viena.")).verdict != ok)
    }

    @Test fun `Stichwörter nur als ganze Wörter`() {
        assertTrue(AnswerMatcher.hasKeyword("No, no trabajé.", "no"))
        assertTrue(!AnswerMatcher.hasKeyword("Bueno, buenas noches", "no"))
        assertTrue(!AnswerMatcher.hasKeyword("casi nada", "sí"))
        assertTrue(AnswerMatcher.hasKeyword("Tengo una reservación", "reserv*"))
        assertTrue(AnswerMatcher.acceptsResponse(listOf("sí, trabajé mucho"), listOf("si", "no", "trabaje")))
        assertTrue(!AnswerMatcher.acceptsResponse(listOf("bueno, buenas noches"), listOf("si", "no", "trabaje")))
    }

    @Test fun `große Zahlen und Uhrzeiten aus der Spracherkennung`() {
        val ok = AnswerMatcher.Verdict.CORRECT
        assertEquals(ok, AnswerMatcher.check(listOf("Cuesta 150 pesos"), listOf("Cuesta ciento cincuenta pesos.")).verdict)
        assertEquals(ok, AnswerMatcher.check(listOf("Nací en 1990"), listOf("Nací en mil novecientos noventa.")).verdict)
        assertEquals(ok, AnswerMatcher.check(listOf("cuesta 1.250 bolívares"), listOf("Cuesta mil doscientos cincuenta bolívares.")).verdict)
        assertEquals(ok, AnswerMatcher.check(listOf("son las 3:15"), listOf("Son las tres y cuarto.")).verdict)
        assertEquals(ok, AnswerMatcher.check(listOf("son las 2:45"), listOf("Son las tres menos cuarto.")).verdict)
        assertEquals(ok, AnswerMatcher.check(listOf("es la 1:30"), listOf("Es la una y media.")).verdict)
        assertEquals(ok, AnswerMatcher.check(listOf("a las 20:00"), listOf("A las ocho.")).verdict)
        assertEquals("dieciseis", AnswerMatcher.normalize("16"))
    }
}
