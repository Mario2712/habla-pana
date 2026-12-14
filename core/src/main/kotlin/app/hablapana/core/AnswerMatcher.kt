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

    /** Kleinschreibung, ohne Akzente, ohne Satzzeichen. */
    fun normalize(s: String): String {
        val lower = s.lowercase(Locale.ROOT)
        val noAccents = Normalizer.normalize(lower, Normalizer.Form.NFD).replace(marks, "")
        return noAccents.replace(nonWord, " ").replace(spaces, " ").trim()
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
