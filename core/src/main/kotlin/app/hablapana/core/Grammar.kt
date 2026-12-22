package app.hablapana.core

import kotlinx.serialization.Serializable
import kotlin.random.Random

/** Verbtabellen der Grammatikecke. */
@Serializable
data class VerbBook(
    val persons: List<String>,
    val tenses: List<TenseInfo>,
    val verbs: List<Verb>,
    /** Eine Person, die nur zum Verstehen gezeigt und nie abgefragt wird (Spanisch: vosotros) */
    val extraPerson: ExtraPerson? = null,
) {
    fun tense(id: String): TenseInfo? = tenses.firstOrNull { it.id == id }
}

@Serializable
data class ExtraPerson(
    /** z. B. "vosotros" */
    val name: String,
    /** Hinweis in der Tabelle, z. B. "Spanien, nur verstehen" */
    val note: String,
    /** Ab dieser Lektion sichtbar */
    val lesson: Int,
)

@Serializable
data class TenseInfo(val id: String, val de: String, val lesson: Int)

@Serializable
data class Verb(
    val infinitive: String,
    val de: String,
    /** In dieser Lektion zum ersten Mal verwendet */
    val lesson: Int,
    val irregular: Boolean,
    /** Zeit → Formen (5 Personen, beim Befehl eine Form) */
    val forms: Map<String, List<String>>,
    /** Zeit → Form der [VerbBook.extraPerson] (beim Befehl: deren Befehlsform) */
    val extra: Map<String, String> = emptyMap(),
)

/** Ein Thema der Grammatikecke: Text, Tabellen, Beispiele, Verweise auf Lektionen, Kurztest. */
@Serializable
data class GrammarTopic(
    val id: String,
    val title: String,
    val cover: String,
    /** Ab dieser Lektion ist das Thema „dran“ (lesen kann man es immer) */
    val after: Int,
    val intro: String,
    val blocks: List<GrammarBlock>,
    val lessons: List<Int>,
    val quiz: List<StoryQuestion>,
) {
    /** Ab welcher Lektion ein Abschnitt sichtbar ist */
    fun blockAfter(b: GrammarBlock): Int = maxOf(after, b.after)

    /** Nur die Abschnitte, die in den Lektionen bis [reached] schon vorkamen */
    fun visibleBlocks(reached: Int): List<GrammarBlock> = blocks.filter { blockAfter(it) <= reached }

    /** Ab dieser Lektion ist das ganze Thema sichtbar (und der Kurztest freigeschaltet) */
    val complete: Int get() = blocks.maxOfOrNull { blockAfter(it) } ?: after

    /** Lektionen, in denen noch Abschnitte dazukommen */
    fun upcoming(reached: Int): List<Int> = blocks.map { blockAfter(it) }.filter { it > reached }.distinct().sorted()
}

/** Baustein eines Themas: type = text, table oder examples. */
@Serializable
data class GrammarBlock(
    val type: String,
    val de: String = "",
    val header: List<String> = emptyList(),
    val rows: List<List<String>> = emptyList(),
    /** Spalten, die beim Antippen einer Zeile vorgelesen werden */
    val speak: List<Int> = emptyList(),
    val items: List<WordPair> = emptyList(),
    /** Sichtbar ab dieser Lektion (0 = wie das Thema) */
    val after: Int = 0,
)

object Grammar {
    fun validate(topic: GrammarTopic): List<String> {
        val p = mutableListOf<String>()
        val at = "Thema ${topic.id}"
        if (topic.blocks.isEmpty()) p += "$at: keine Inhalte"
        topic.blocks.forEachIndexed { i, b ->
            when (b.type) {
                "text" -> if (b.de.isBlank()) p += "$at, Block ${i + 1}: Text fehlt"
                "table" -> {
                    val width = b.header.size
                    if (b.rows.isEmpty() || b.rows.any { it.size != width }) p += "$at, Block ${i + 1}: Tabelle ungleichmäßig"
                    if (b.speak.any { it !in 0 until width }) p += "$at, Block ${i + 1}: Vorlese-Spalte außerhalb"
                }
                "examples" -> if (b.items.isEmpty()) p += "$at, Block ${i + 1}: keine Beispiele"
                else -> p += "$at, Block ${i + 1}: unbekannter Typ ${b.type}"
            }
        }
        if (topic.quiz.size != 5) p += "$at: Kurztest braucht 5 Fragen"
        topic.quiz.forEachIndexed { i, q -> if (q.answer !in q.options.indices) p += "$at, Frage ${i + 1}: Antwort außerhalb" }
        if (topic.lessons.any { it !in 1..LAST_LESSON } || topic.after !in 1..LAST_LESSON) p += "$at: Lektionsnummer außerhalb 1–$LAST_LESSON"
        if (topic.blocks.any { it.after !in 0..LAST_LESSON }) p += "$at: Abschnitt mit Lektionsnummer außerhalb 0–$LAST_LESSON"
        if (topic.blocks.none { it.after == 0 || it.after <= topic.after }) p += "$at: beim Freischalten ist noch kein Abschnitt sichtbar"
        return p
    }
}

/** Konjugationstrainer: Verb, Person und Zeit vorgegeben, die Form wird gesprochen. */
object ConjugationTrainer {
    const val ROUND = 12
    val TRAINABLE = listOf("presente", "indefinido", "imperfecto", "futuro", "condicional")
    private val PRONOUNS = listOf("yo", "tú", "él", "nosotros", "ellos")
    private val ALT_PRONOUNS = mapOf(2 to listOf("ella", "usted"), 4 to listOf("ellas", "ustedes"))

    /** Zeiten, die bis zur Lektion [upTo] vorkamen (Gegenwart immer). */
    fun tenses(book: VerbBook, upTo: Int): List<TenseInfo> =
        book.tenses.filter { it.id in TRAINABLE && (it.id == "presente" || it.lesson <= upTo) }

    fun round(book: VerbBook, upTo: Int, random: Random = Random.Default, n: Int = ROUND, tense: String? = null): List<Step.Practice> {
        val tenses = tense?.let { t -> book.tenses.filter { it.id == t } } ?: tenses(book, upTo)
        val verbs = book.verbs.filter { it.lesson <= upTo }
        if (verbs.isEmpty() || tenses.isEmpty()) return emptyList()
        val seen = mutableSetOf<String>()
        val out = mutableListOf<Step.Practice>()
        var guard = 0
        while (out.size < n && guard++ < n * 20) {
            val v = verbs.random(random)
            val t = tenses.random(random)
            val forms = v.forms[t.id] ?: continue
            val i = forms.indices.random(random)
            val form = forms[i]
            val key = "${v.infinitive}/${t.id}/$i"
            if (!seen.add(key)) continue
            val pronoun = PRONOUNS[i]
            out += Step.Practice(
                de = "${v.infinitive} · ${book.persons[i]} · ${t.de}",
                es = "$pronoun $form",
                alt = listOf(form) + ALT_PRONOUNS[i].orEmpty().map { "$it $form" },
                hint = "${v.infinitive} = ${v.de}",
                note = if (v.irregular) "unregelmäßig" else null,
                // Verb und Person in der Zielsprache vorlesen, die Zeitform auf Deutsch
                say = listOf(Segment(es = v.infinitive), Segment(es = book.persons[i].replace(" / ", " o ")), Segment(de = t.de)),
            )
        }
        return out
    }
}
