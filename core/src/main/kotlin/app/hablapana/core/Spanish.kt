package app.hablapana.core

import kotlin.random.Random

/**
 * Sprachpaket Spanisch (Lateinamerika, mit venezolanischer Würze).
 * Vorlage für weitere Sprachen: Felder und Funktionen von [LanguagePack] neu füllen,
 * Zahlwörter und Zahlen-Training ([SpanishNumbers], [NumberDrills]) in der neuen Sprache schreiben.
 */
object Spanish : LanguagePack {
    override val name = "Spanisch"
    override val voiceTitle = "Spanische Stimme"
    override val voiceMissing = "Keine spanische Stimme gefunden. Installiere unter „Weitere Stimmen“ Spanisch (USA oder Mexiko)."
    override val flag = "🇪🇸"
    override val mentor = "Andrés"
    override val passiveBadge = "🇪🇸 In Spanien"
    override val sampleTarget = "¡Epa, pana! ¿Qué más? Quiero una arepa de queso y un marrón, por favor."
    override val sampleGerman = "Hallo! Schön, dass du da bist. Heute gehen wir mit Andrés in die Arepera und bestellen Frühstück."
    override val phrases = Phrases(
        hello = "¡Hola!", veryGood = "¡Muy bien!", almost = "¡Casi!", excellent = "¡Excelente!", perfect = "¡Perfecto!", great = "¡Chévere!",
        good = "¡Bien!", letsGo = "¡Vamos!", done = "¡Listo!",
        morning = "¡Buenos días!", afternoon = "¡Buenas tardes!", evening = "¡Buenas noches!",
    )

    // Lateinamerikanische Stimmen bevorzugen
    override val voiceLocales = listOf("es-US", "es-MX", "es-419", "es-CO", "es")
    override val voiceLanguage = "es"
    override val voiceCountries = listOf("US", "MX", "CO", "VE", "419", "AR", "ES")
    override val recognizerLocale = "es-US"
    override val regionalVoices = mapOf("ES" to listOf("es-ES"))

    override val subjectPronouns = setOf("yo", "tu", "el", "ella", "usted", "nosotros", "nosotras", "ellos", "ellas", "ustedes")
    override val fillers = setOf("si", "bueno", "pues", "oye", "mira", "ah", "eh", "ay", "este", "entonces")
    override val ignoredPhrases = listOf("por favor")

    override fun number(n: Int) = SpanishNumbers.words(n)

    /** 3:15 → tres y cuarto, 3:30 → tres y media, 2:45 → tres menos cuarto, 8:00 → ocho; 24 Stunden werden zu 12. */
    override fun clock(h: Int, m: Int): String? {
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

    /** Spanische Sätze erkennt man an ¿ und ¡ am Anfang. */
    override fun looksLikeTarget(text: String) = text.trimStart().firstOrNull()?.let { it == '¿' || it == '¡' } == true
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
