package app.hablapana.core

import kotlinx.serialization.Serializable

/** Eine gemeldete Stelle: „Stimmt nicht“, mit Ort, Inhalt, Grund und Notiz. */
@Serializable
data class Report(
    val day: Long,
    /** z. B. „Lektion 3, Schritt 12“ oder „Szene Im Café“ */
    val place: String,
    val es: String,
    val de: String = "",
    val reason: String,
    val note: String = "",
)

/** Lernstand einer Sprechübung über alle Versuche: für die automatische Liste der Problemstellen. */
@Serializable
data class Attempts(
    val es: String,
    val de: String = "",
    val right: Int = 0,
    val almost: Int = 0,
    val wrong: Int = 0,
    /** Die letzten drei Dinge, die die Spracherkennung gehört hat (bei Fehlversuchen) */
    val heard: List<String> = emptyList(),
) {
    val misses: Int get() = almost + wrong

    /** Hartnäckig: mindestens drei Fehlversuche und öfter daneben als getroffen */
    val isProblem: Boolean get() = misses >= 3 && misses > right
}

object Reports {
    val REASONS = listOf(
        "Das ${Language.current.name} klingt falsch oder unnatürlich",
        "Die Übersetzung passt nicht",
        "Die Spracherkennung hat mich falsch bewertet",
        "Die Erklärung ist unklar",
        "Etwas anderes",
    )

    /** Was ein Schritt zeigt, kurz als Spanisch und Deutsch, für die Meldung. */
    fun describe(step: Step): Pair<String, String> = when (step) {
        is Step.Practice -> step.es to step.de
        is Step.Transform -> "${step.from} → ${step.es}" to step.task
        is Step.Build -> step.es to step.de
        is Step.Gap -> step.solved to step.de
        is Step.Listen -> step.es to step.options[step.answer]
        is Step.Respond -> step.prompt to step.situation
        is Step.Explain -> step.segments.filter { it.lang == Lang.ES }.joinToString(" · ") { it.text } to
            step.segments.filter { it.lang == Lang.DE }.joinToString(" ") { it.text }
        is Step.Dialog -> step.lines.joinToString(" / ") { it.es } to step.title
        is Step.Vocab -> step.words.joinToString(" · ") { it.es } to step.words.joinToString(" · ") { it.de }
        is Step.Match -> step.pairs.joinToString(" · ") { it.es } to step.pairs.joinToString(" · ") { it.de }
        is Step.Discover -> step.examples.joinToString(" · ") { it.es } to step.question
        is Step.Grammar -> step.rows.joinToString(" · ") { it.joinToString(" ") } to step.title
        is Step.Pattern -> step.es to step.de
        is Step.Speak -> step.example to step.situation
        is Step.Quiz -> step.options[step.answer] to step.question
        is Step.Goals -> "" to step.items.joinToString(" · ")
        is Step.Section -> "" to step.title
    }

    /** Problemstellen: hartnäckige Sätze zuerst. */
    fun problems(attempts: Map<String, Attempts>): List<Attempts> =
        attempts.values.filter { it.isProblem }.sortedWith(compareByDescending<Attempts> { it.misses - it.right }.thenBy { it.es })

    /** Alle Meldungen und Problemstellen als Text zum Teilen (z. B. per WhatsApp oder E-Mail). */
    fun asText(reports: List<Report>, problems: List<Attempts> = emptyList()): String = buildString {
        appendLine("Habla Pana · gemeldete Stellen (${reports.size})")
        reports.forEachIndexed { i, r ->
            appendLine()
            appendLine("${i + 1}. ${r.place}")
            if (r.es.isNotBlank()) appendLine("   ES: ${r.es}")
            if (r.de.isNotBlank()) appendLine("   DE: ${r.de}")
            appendLine("   Grund: ${r.reason}")
            if (r.note.isNotBlank()) appendLine("   Notiz: ${r.note}")
        }
        if (problems.isNotEmpty()) {
            appendLine()
            appendLine("Problemstellen, automatisch gesammelt (${problems.size})")
            problems.forEachIndexed { i, a ->
                appendLine()
                appendLine("${i + 1}. ES: ${a.es}")
                if (a.de.isNotBlank()) appendLine("   DE: ${a.de}")
                appendLine("   ${a.right}× richtig, ${a.almost}× fast, ${a.wrong}× falsch")
                if (a.heard.isNotEmpty()) appendLine("   Gehört: " + a.heard.joinToString(" | ") { "„$it“" })
            }
        }
    }.trimEnd()
}
