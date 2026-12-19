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

    /**
     * Uhrzeit, wie man sie sagt: 3:15 → tres y cuarto, 3:30 → tres y media, 2:45 → tres menos cuarto,
     * 8:00 → ocho, 1:10 → una y diez. 24-Stunden-Zeiten werden auf 12 Stunden umgerechnet.
     */
    fun clockWords(h: Int, m: Int): String? {
        if (h !in 0..23 || m !in 0..59) return null
        fun hour(x: Int): String { val h12 = ((x + 11) % 12) + 1; return if (h12 == 1) "una" else SpanishNumbers.words(h12) }
        return when {
            m == 0 -> hour(h)
            m == 15 -> "${hour(h)} y cuarto"
            m == 30 -> "${hour(h)} y media"
            m == 45 -> "${hour(h + 1)} menos cuarto"
            m < 30 -> "${hour(h)} y ${SpanishNumbers.words(m)}"
            else -> "${hour(h + 1)} menos ${SpanishNumbers.words(60 - m)}"
        }
    }

    /** Kleinschreibung, ohne Akzente, ohne Satzzeichen; Ziffern (bis 999 999) und Uhrzeiten als spanische Wörter. */
    fun normalize(s: String): String {
        val lower = s.lowercase(Locale.ROOT)
        val grouped = lower.replace(thousands) { m -> m.groupValues[1] + m.groupValues[2] }
        val timed = grouped.replace(clock) { m -> clockWords(m.groupValues[1].toInt(), m.groupValues[2].toInt()) ?: m.value }
        val words = timed.replace(digits) { m -> m.value.toIntOrNull()?.takeIf { it <= 999_999 }?.let { SpanishNumbers.words(it) } ?: m.value }
        val noAccents = Normalizer.normalize(words, Normalizer.Form.NFD).replace(marks, "")
        return noAccents.replace(nonWord, " ").replace(spaces, " ").trim()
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
            val s = maxOf(similarity(h, e), similarity(relax(h), relax(e)))
            if (s > best.score) best = Result(verdictFor(s), s, h, e)
        }
        return best
    }

    private val subjectPronouns = setOf("yo", "tu", "el", "ella", "usted", "nosotros", "nosotras", "ellos", "ellas", "ustedes")
    private val fillers = setOf("si", "bueno", "pues", "oye", "mira", "ah", "eh", "ay", "este", "entonces")

    /**
     * Was beim Sprechen nicht als Fehler zählt: Subjektpronomen am Satzanfang (yo trabajo = trabajo),
     * Füllwörter am Anfang (bueno, pues, sí, oye …) und „por favor“ an beliebiger Stelle.
     * „no“ bleibt immer erhalten, weil es die Bedeutung ändert.
     */
    fun relax(s: String): String {
        val words = normalize(s).replace("por favor", " ").split(" ").filter { it.isNotBlank() }.toMutableList()
        while (words.size > 1 && words.first() in fillers) words.removeAt(0)
        if (words.size > 1 && words.first() in subjectPronouns) words.removeAt(0)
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
