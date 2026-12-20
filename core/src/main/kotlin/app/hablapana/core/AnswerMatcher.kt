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

    private val digits = Regex("\\b\\d{1,6}\\b")
    /** 1.250 oder 1,250 (Tausendertrennzeichen) → 1250 */
    private val thousands = Regex("\\b(\\d{1,3})[.,](\\d{3})\\b")
    /** Uhrzeit wie 3:15 oder 20:45 */
    private val clock = Regex("\\b(\\d{1,2}):(\\d{2})\\b")

    /** Uhrzeit, wie man sie in der Zielsprache sagt (siehe [LanguagePack.clock]). */
    fun clockWords(h: Int, m: Int): String? = Language.current.clock(h, m)

    /** Kleinschreibung, ohne Akzente, ohne Satzzeichen; Ziffern (bis 999 999) und Uhrzeiten als Wörter der Zielsprache. */
    fun normalize(s: String): String {
        val lower = s.lowercase(Locale.ROOT)
        val grouped = lower.replace(thousands) { m -> m.groupValues[1] + m.groupValues[2] }
        val timed = grouped.replace(clock) { m -> clockWords(m.groupValues[1].toInt(), m.groupValues[2].toInt()) ?: m.value }
        val words = timed.replace(digits) { m -> m.value.toIntOrNull()?.takeIf { it <= 999_999 }?.let { Language.current.number(it) } ?: m.value }
        val noAccents = Normalizer.normalize(words, Normalizer.Form.NFD).replace(marks, "")
        return noAccents.replace(nonWord, " ").replace(spaces, " ").trim()
    }

    /** Zahlwort der Zielsprache (ohne Akzente) für 0 bis 100, sonst null. */
    fun numberWords(n: Int): String? = if (n in 0..100) normalize(Language.current.number(n)) else null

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
            val s = maxOf(similarity(h, e), similarity(relax(h), relax(e)))
            if (s > best.score) best = Result(verdictFor(s), s, h, e)
        }
        return best
    }


    /**
     * Was beim Sprechen nicht als Fehler zählt: Subjektpronomen am Satzanfang (yo trabajo = trabajo),
     * Füllwörter am Anfang (bueno, pues, sí, oye …) und „por favor“ an beliebiger Stelle.
     * „no“ bleibt immer erhalten, weil es die Bedeutung ändert.
     */
    fun relax(s: String): String {
        val lang = Language.current
        val cleaned = lang.ignoredPhrases.fold(" " + normalize(s) + " ") { t, p -> t.replace(" " + normalize(p) + " ", " ") }
        val words = cleaned.split(" ").filter { it.isNotBlank() }.toMutableList()
        while (words.size > 1 && words.first() in lang.fillers) words.removeAt(0)
        if (words.size > 1 && words.first() in lang.subjectPronouns) words.removeAt(0)
        return words.joinToString(" ")
    }

    /**
     * Kommt das Stichwort im Text als ganzes Wort (oder Wortfolge) vor? Mit * am Ende zählt
     * auch ein Wortanfang: reserv* passt auf reserva und reservación. Kein Treffer mitten im Wort
     * („no“ passt nicht auf „bueno“).
     */
    fun hasKeyword(text: String, keyword: String): Boolean {
        val prefix = keyword.trim().endsWith("*")
        val k = normalize(keyword.trim().removeSuffix("*"))
        if (k.isEmpty()) return false
        val t = " " + normalize(text) + " "
        return if (prefix) t.contains(" $k") else t.contains(" $k ")
    }

    /** Antwort in eigenen Worten: passt, wenn ein Stichwort vorkommt oder sie einer Lösung sehr nahekommt. */
    fun acceptsResponse(heard: List<String>, accepted: List<String>): Boolean =
        heard.any { h -> accepted.any { hasKeyword(h, it) } } || check(heard, accepted).verdict == Verdict.CORRECT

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
