package app.hablapana.core

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Android benutzt für reguläre Ausdrücke ICU, und ICU verlangt eine maskierte schließende
 * geschweifte Klammer, wo die Java-Version auf dem Rechner sie durchgehen lässt.
 * Dieser Test findet solche Muster im Quelltext, bevor sie auf dem Handy abstürzen.
 */
class RegexAndroidTest {
    private val literal = Regex("Regex\\(\"((?:[^\"\\\\]|\\\\.)*)\"")

    /** Eine } ohne \\ davor, die nicht ein {n}, {n,m} oder \\p{…} abschließt. */
    private fun unescapedBrace(pattern: String): Boolean {
        val p = pattern.replace("\\\\", "\\")
        var i = 0
        var open = false
        while (i < p.length) {
            when (p[i]) {
                '\\' -> {
                    // \p{…} überspringen, sonst nur das maskierte Zeichen
                    if (i + 2 < p.length && p[i + 1] in "pP" && p[i + 2] == '{') i = p.indexOf('}', i + 3).coerceAtLeast(i + 2)
                    else i++
                }
                '{' -> open = true
                '}' -> if (open) open = false else return true
            }
            i++
        }
        return false
    }

    @Test fun `Muster laufen auch unter Android`() {
        assertTrue(unescapedBrace("\\\\{(\\\\w+)}"))
        assertTrue(!unescapedBrace("\\\\{(\\\\w+)\\\\}"))
        assertTrue(!unescapedBrace("\\\\b\\\\d{1,6}\\\\b") && !unescapedBrace("[^\\\\p{L}\\\\p{N} ]"))
        val roots = listOf(File("src/main/kotlin"), File("../app/src/main/kotlin"))
        val bad = roots.filter { it.exists() }.flatMap { r -> r.walk().filter { it.extension == "kt" }.toList() }.flatMap { f ->
            literal.findAll(f.readText()).map { it.groupValues[1] }.filter(::unescapedBrace).map { "${f.name}: $it" }.toList()
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
}
