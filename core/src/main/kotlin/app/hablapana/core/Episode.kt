package app.hablapana.core

import kotlin.random.Random

/**
 * Hörlektion: eine ganze Lektion als durchgehender Hörfluss, wie eine Podcast-Folge.
 * Erklärungen werden vorgelesen, Übungssätze abgefragt (Satz, Denkpause, Lösung),
 * Dialoge mit verteilten Stimmen gespielt. Alles, was einen Bildschirm braucht
 * (Paare finden, Quiz), fällt weg.
 */
object Episode {
    /** Zeit für „Erzähl mal“ und für freie Antworten */
    const val SPEAK_MILLIS = 20_000L
    const val RESPOND_MILLIS = 6_000L

    fun build(lesson: Lesson, random: Random = Random(lesson.number)): List<Cue> {
        val out = mutableListOf<Cue>()
        fun de(t: String) { clean(t).takeIf { it.isNotBlank() }?.let { out += Cue.Say(it, Lang.DE) } }
        fun es(t: String, pitch: Float = 1f, region: String? = null) { clean(t).takeIf { it.isNotBlank() }?.let { out += Cue.Say(it, Lang.ES, pitch, region) } }
        fun auto(t: String) = if (looksTarget(t)) es(t) else de(t)
        fun prompt(item: RunItem) { out += Cue.Prompt(item.copy(de = clean(item.de), es = clean(item.es), from = item.from?.let(::clean))) }
        fun example(tip: String) {
            val ex = tip.substringAfter("Zum Beispiel:", "").trim()
            if (ex.isNotEmpty()) { de("Zum Beispiel:"); es(ex) }
        }

        de(if (lesson.isToolbox) "${lesson.label}." else "Hörlektion ${lesson.number}.")
        es(lesson.title)
        de(lesson.subtitle)
        out += Cue.Pause(600)

        for (step in lesson.steps) {
            when (step) {
                is Step.Section -> auto(step.title)
                is Step.Explain -> {
                    step.badge?.let { de("$it.") }
                    step.segments.forEach { if (it.lang == Lang.ES) es(it.text, region = it.region) else de(it.text) }
                }
                is Step.Vocab -> {
                    de("Die neuen Wörter.")
                    step.words.forEach { w -> es(w.es); de(w.de) }
                }
                is Step.Practice -> prompt(RunItem(step.de, step.es, say = step.say))
                is Step.Transform -> prompt(RunItem(step.task, step.es, from = step.from))
                is Step.Build -> prompt(RunItem(step.de, step.es))
                is Step.Gap -> prompt(RunItem(step.de, step.solved))
                is Step.Pattern -> Patterns.generate(step, random, 3).forEach { prompt(RunItem(it.de, it.es)) }
                is Step.Dialog -> {
                    de(if (step.title.isNotBlank() && !looksTarget(step.title)) "Hör zu: ${step.title}." else "Hör zu.")
                    if (step.title.isNotBlank() && looksTarget(step.title)) es(step.title)
                    step.lines.forEach { es(it.es, if (step.isFemale(it.speaker)) FEMALE else MALE, step.regions[it.speaker]) }
                    out += Cue.Pause(600)
                }
                is Step.Listen -> {
                    de("Hör zu. Was bedeutet das?")
                    es(step.es, region = step.region)
                    out += Cue.Pause(2500)
                    de(step.options[step.answer])
                }
                is Step.Discover -> {
                    de("Hör auf das Muster.")
                    step.examples.forEach { es(it.es); de(it.de) }
                    if (step.explanation.isNotBlank()) de(step.explanation)
                }
                is Step.Grammar -> {
                    de("Kurz zusammengefasst: ${step.title}.")
                    step.rows.take(8).forEach { row -> es(step.spoken(row)) }
                }
                is Step.Speak -> {
                    de("Erzähl mal! ${step.situation}")
                    de("Du hast zwanzig Sekunden. Los!")
                    out += Cue.Pause(SPEAK_MILLIS)
                    de("Zum Beispiel:")
                    es(step.example)
                }
                is Step.Respond -> {
                    de(step.situation)
                    es(step.prompt, if (step.female) FEMALE else MALE)
                    out += Cue.Pause(RESPOND_MILLIS)
                    example(step.tip)
                }
                is Step.Quiz, is Step.Match, is Step.Goals -> Unit
            }
        }
        de("Das war ${if (lesson.isToolbox) lesson.label else "Hörlektion ${lesson.number}"}.")
        es(Language.current.phrases.veryGood)
        return out
    }

    const val FEMALE = 1.25f
    const val MALE = 0.85f

    /** Überschriften in der Zielsprache bekommen die Stimme der Zielsprache (siehe [LanguagePack.looksLikeTarget]). */
    fun looksTarget(text: String): Boolean = Language.current.looksLikeTarget(text)

    /**
     * Macht Text vorlesbar: ohne Emojis und Symbole (die Sprachausgabe würde sie vorlesen),
     * Pfeile und Schrägstriche als Pausen.
     */
    fun clean(text: String): String {
        val sb = StringBuilder()
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            i += Character.charCount(cp)
            val type = Character.getType(cp)
            val drop = type == Character.OTHER_SYMBOL.toInt() || type == Character.MODIFIER_SYMBOL.toInt() ||
                cp == 0x200D || cp in 0xFE00..0xFE0F || cp in 0x1F1E6..0x1F1FF || cp in 0xE0020..0xE007F
            when {
                drop -> Unit
                cp == '→'.code || cp == '/'.code -> sb.append(", ")
                else -> sb.appendCodePoint(cp)
            }
        }
        return sb.toString()
            .replace(Regex("\\s+,"), ",")
            .replace(Regex(",(\\s*,)+"), ",")
            .replace(Regex("\\s+"), " ")
            .trim().trimStart(',', ' ')
    }
}
