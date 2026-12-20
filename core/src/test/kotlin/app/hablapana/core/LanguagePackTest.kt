package app.hablapana.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Das Sprachpaket bündelt alles Sprachspezifische im Code. */
class LanguagePackTest {
    @Test fun `Bewertung nutzt das Sprachpaket`() {
        val es = Language.current
        assertEquals("tres y cuarto", es.clock(15, 15))
        assertEquals("ciento cincuenta", AnswerMatcher.normalize("150"))
        assertEquals("trabajo en viena", AnswerMatcher.relax("Bueno, yo trabajo en Viena, por favor"))
        assertTrue(es.looksLikeTarget("¿Qué tal?") && !es.looksLikeTarget("Hör zu"))
    }

    /**
     * Zeichenketten mit ¡ ¿ oder dem Sprachnamen gehören ins Sprachpaket (Spanish.kt).
     * Ausnahme: die Themen der Sprechprobe (Practice.kt) sind Kursinhalt wie die JSON-Dateien.
     */
    @Test fun `Spanisches steht nur im Sprachpaket`() {
        val allowed = setOf("Spanish.kt", "Practice.kt", "LanguagePack.kt")
        val literal = Regex("\"((?:[^\"\\\\\\n]|\\\\.)*)\"")
        val suspicious = Regex("[¡¿]|Spanisch|spanisch|\"es-[A-Z0-9]")
        val roots = listOf(File("src/main/kotlin"), File("../app/src/main/kotlin"))
        val bad = roots.filter { it.exists() }.flatMap { r -> r.walk().filter { it.extension == "kt" && it.name !in allowed }.toList() }.flatMap { f ->
            f.readLines().withIndex()
                .filter { (_, line) -> !line.trimStart().startsWith("//") && !line.trimStart().startsWith("*") && !line.trimStart().startsWith("/**") && "Regex(" !in line }
                .flatMap { (i, line) -> literal.findAll(line).map { it.value }.filter { suspicious.containsMatchIn(it) }.map { "${f.name}:${i + 1}: $it" } }
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
}
