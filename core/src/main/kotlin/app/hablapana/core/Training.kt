package app.hablapana.core

import kotlinx.serialization.Serializable
import kotlin.random.Random

/** Trainingsaufgabe außerhalb der Lektionen, freigeschaltet nach Lektion [after]. */
@Serializable
data class Drill(val category: String, val after: Int, val step: Step)

object Training {
    const val QUESTIONS = "fragen"
    const val PERSONS = "personen"
    const val MISTAKES = "fehler"
    const val ROUND = 10

    fun unlocked(drills: List<Drill>, category: String, reached: Int) = drills.filter { it.category == category && it.after <= reached }

    fun round(drills: List<Drill>, category: String, reached: Int, random: Random = Random.Default, n: Int = ROUND): List<Step> =
        unlocked(drills, category, reached).shuffled(random).take(n).map { it.step }

    /** Trainingsaufgaben als Pseudo-Lektion, damit sie im täglichen Mix mitlaufen. */
    fun asLesson(drills: List<Drill>, reached: Int): Lesson = Lesson(
        id = "training", number = 0, title = "Training",
        steps = drills.filter { it.category != MISTAKES && it.after <= reached }.map { it.step },
    )
}

/** Spanische Zahlwörter (0 bis 999 999). */
object SpanishNumbers {
    private val small = listOf(
        "cero", "uno", "dos", "tres", "cuatro", "cinco", "seis", "siete", "ocho", "nueve",
        "diez", "once", "doce", "trece", "catorce", "quince", "dieciséis", "diecisiete", "dieciocho", "diecinueve",
        "veinte", "veintiuno", "veintidós", "veintitrés", "veinticuatro", "veinticinco", "veintiséis", "veintisiete", "veintiocho", "veintinueve",
    )
    private val tens = mapOf(3 to "treinta", 4 to "cuarenta", 5 to "cincuenta", 6 to "sesenta", 7 to "setenta", 8 to "ochenta", 9 to "noventa")
    private val hundreds = listOf("", "ciento", "doscientos", "trescientos", "cuatrocientos", "quinientos", "seiscientos", "setecientos", "ochocientos", "novecientos")

    /** Vor einem Nomen oder „mil“ wird „uno“ zu „un“ (veintiuno → veintiún). */
    fun apocope(w: String): String = when {
        w.endsWith("veintiuno") -> w.removeSuffix("veintiuno") + "veintiún"
        w.endsWith("uno") -> w.removeSuffix("o")
        else -> w
    }

    fun words(n: Int): String {
        require(n in 0..999_999)
        if (n < 30) return small[n]
        if (n < 100) return tens.getValue(n / 10) + if (n % 10 == 0) "" else " y " + small[n % 10]
        if (n == 100) return "cien"
        if (n < 1000) return hundreds[n / 100] + if (n % 100 == 0) "" else " " + words(n % 100)
        val th = n / 1000
        val head = if (th == 1) "mil" else apocope(words(th)) + " mil"
        return head + if (n % 1000 == 0) "" else " " + words(n % 1000)
    }
}

/** Zahlen hören: Preise, Uhrzeiten, Daten, Telefonnummern als Höraufgaben mit ähnlichen Ablenkern. */
object NumberDrills {
    private val MONTHS = listOf("enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre")

    /** Welche Arten schon dran waren: Preise ab L5, Uhrzeit ab L9, Datum ab L9, große Zahlen ab L13, Telefon ab L24. */
    fun kinds(reached: Int): List<String> = buildList {
        add("precio")
        if (reached >= 9) { add("hora"); add("fecha") }
        if (reached >= 13) add("grande")
        if (reached >= 24) add("telefono")
    }

    fun round(reached: Int, random: Random = Random.Default, n: Int = Training.ROUND): List<Step.Listen> {
        val ks = kinds(reached)
        return (0 until n).map { make(ks.random(random), random) }
    }

    fun make(kind: String, random: Random): Step.Listen = when (kind) {
        "hora" -> time(random)
        "fecha" -> date(random)
        "grande" -> price(random, big = true)
        "telefono" -> phone(random)
        else -> price(random, big = false)
    }

    private fun listen(es: String, right: String, wrong: List<String>, random: Random): Step.Listen {
        val options = (listOf(right) + wrong.distinct().filter { it != right }.take(2)).shuffled(random)
        return Step.Listen(es, options, options.indexOf(right))
    }

    /** Endet die Zahl auf „uno“, heißt es vor einem Nomen „un“ (veintiún dólares). */
    private fun beforeNoun(w: String) = SpanishNumbers.apocope(w)

    private fun price(random: Random, big: Boolean): Step.Listen {
        val v = if (big) random.nextInt(120, 9_000) / 10 * 10 else random.nextInt(2, 100)
        val cur = if (big) "bolívares" to "Bs" else listOf("dólares" to "$", "pesos" to "Pesos").random(random)
        val swapped = v.toString().let { s -> if (s.length >= 2) (s.substring(0, s.length - 2) + s.last() + s[s.length - 2]).toInt() else v + 10 }
        val wrong = listOf(swapped, v + if (big) 100 else 10, (v - if (big) 100 else 10).coerceAtLeast(1)).filter { it != v }
        val es = "Cuesta ${beforeNoun(SpanishNumbers.words(v))} ${cur.first}."
        return listen(es, "$v ${cur.second}", wrong.map { "$it ${cur.second}" }, random)
    }

    private fun time(random: Random): Step.Listen {
        val h = random.nextInt(1, 13)
        val m = listOf(0, 5, 10, 15, 20, 30, 40, 45, 50).random(random)
        val (es, shown) = if (m <= 30) {
            val hh = if (h == 1) "Es la una" else "Son las ${SpanishNumbers.words(h)}"
            val mm = when (m) { 0 -> " en punto"; 15 -> " y cuarto"; 30 -> " y media"; else -> " y ${SpanishNumbers.words(m)}" }
            "$hh$mm." to "%d:%02d".format(h, m)
        } else {
            val next = h % 12 + 1
            val hh = if (next == 1) "Es la una" else "Son las ${SpanishNumbers.words(next)}"
            val mm = if (m == 45) " menos cuarto" else " menos ${SpanishNumbers.words(60 - m)}"
            "$hh$mm." to "%d:%02d".format(h, m)
        }
        val (hh, mm) = shown.split(":").map { it.toInt() }
        val wrong = listOf("%d:%02d".format(hh % 12 + 1, mm), "%d:%02d".format(hh, (mm + 30) % 60), "%d:%02d".format(if (hh == 1) 12 else hh - 1, mm))
        return listen(es, shown, wrong, random)
    }

    private fun date(random: Random): Step.Listen {
        val d = random.nextInt(1, 29)
        val mo = random.nextInt(1, 13)
        val day = if (d == 1) "primero" else SpanishNumbers.words(d)
        val es = "El $day de ${MONTHS[mo - 1]}."
        val wrong = listOf("${d}.${mo % 12 + 1}.", "${(d + 10) % 28 + 1}.$mo.", "${mo}.${d}.".takeIf { mo <= 28 && mo != d } ?: "${d}.${(mo + 5) % 12 + 1}.")
        return listen(es, "$d.$mo.", wrong, random)
    }

    private fun phone(random: Random): Step.Listen {
        val prefix = listOf("0414", "0424", "0412", "0416").random(random)
        val a = random.nextInt(200, 1000)
        val b = random.nextInt(10, 100)
        val c = random.nextInt(10, 100)
        val es = "Mi número es: cero ${SpanishNumbers.words(prefix.substring(1).toInt())}, ${SpanishNumbers.words(a)}, ${SpanishNumbers.words(b)}, ${SpanishNumbers.words(c)}."
        val shown = "$prefix-$a-$b-$c"
        val wrong = listOf(
            "$prefix-$a-$c-$b",
            "$prefix-${if (a >= 900) a - 100 else a + 100}-$b-$c",
            "$prefix-$a-$b-${(c + 11 - 10) % 90 + 10}",
            "$prefix-$a-${(b + 7 - 10) % 90 + 10}-$c",
        )
        return listen(es, shown, wrong, random)
    }
}
