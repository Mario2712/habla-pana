package app.hablapana.core

import java.text.Normalizer
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

/** Vergleicht das Erkannte tolerant mit den erwarteten Antworten. */
object AnswerMatcher {
    enum class Verdict { CORRECT, ALMOST, WRONG }

    data class Result(val verdict: Verdict, val score: Double, val heard: String, val closest: String)

    private const val CORRECT = 0.85
    private const val ALMOST = 0.6

    private val marks = Regex("\\p{Mn}+")
    private val nonWord = Regex("[^\\p{L}\\p{N} ]")
    private val spaces = Regex("\\s+")

    private val digits = Regex("\\b\\d{1,3}\\b")

    /** Kleinschreibung, ohne Akzente, ohne Satzzeichen; Ziffern bis 100 als spanische Wörter. */
    fun normalize(s: String): String {
        val lower = s.lowercase(Locale.ROOT)
        val noAccents = Normalizer.normalize(lower, Normalizer.Form.NFD).replace(marks, "")
        val words = noAccents.replace(digits) { m -> numberWords(m.value.toInt()) ?: m.value }
        return words.replace(nonWord, " ").replace(spaces, " ").trim()
    }

    private val small = listOf(
        "cero", "uno", "dos", "tres", "cuatro", "cinco", "seis", "siete", "ocho", "nueve",
        "diez", "once", "doce", "trece", "catorce", "quince", "dieciseis", "diecisiete", "dieciocho", "diecinueve",
        "veinte", "veintiuno", "veintidos", "veintitres", "veinticuatro", "veinticinco", "veintiseis",
        "veintisiete", "veintiocho", "veintinueve",
    )
    private val tens = mapOf(
        3 to "treinta", 4 to "cuarenta", 5 to "cincuenta", 6 to "sesenta",
        7 to "setenta", 8 to "ochenta", 9 to "noventa",
    )

    /** Spanisches Zahlwort (ohne Akzente) für 0 bis 100, sonst null. */
    fun numberWords(n: Int): String? = when {
        n < 0 -> null
        n < 30 -> small[n]
        n < 100 -> tens.getValue(n / 10) + if (n % 10 == 0) "" else " y " + small[n % 10]
        n == 100 -> "cien"
        else -> null
    }

    fun similarity(a: String, b: String): Double {
        val x = normalize(a)
        val y = normalize(b)
        if (x.isEmpty() && y.isEmpty()) return 1.0
        val d = levenshtein(x, y)
        return 1.0 - d.toDouble() / max(x.length, y.length)
    }

    /**
     * @param heard die Alternativen der Spracherkennung (beste zuerst)
     * @param expected die akzeptierten Lösungen
     */
    fun check(heard: List<String>, expected: List<String>): Result {
        var best = Result(Verdict.WRONG, 0.0, heard.firstOrNull() ?: "", expected.firstOrNull() ?: "")
        for (h in heard) for (e in expected) {
            val s = similarity(h, e)
            if (s > best.score) best = Result(verdictFor(s), s, h, e)
        }
        return best
    }

    private fun verdictFor(score: Double) = when {
        score >= CORRECT -> Verdict.CORRECT
        score >= ALMOST -> Verdict.ALMOST
        else -> Verdict.WRONG
    }

    internal fun levenshtein(a: String, b: String): Int {
        var prev = IntArray(b.length + 1) { it }
        var cur = IntArray(b.length + 1)
        for (i in 1..a.length) {
            cur[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                cur[j] = min(min(cur[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost)
            }
            val t = prev; prev = cur; cur = t
        }
        return prev[b.length]
    }
}
