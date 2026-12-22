package app.hablapana.core

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Eine Lektion, so wie sie als JSON-Datei in `assets/lessons` steht. */
@Serializable
data class Lesson(
    val id: String,
    val number: Int,
    val title: String,
    val subtitle: String = "",
    val minutes: Int = 15,
    /** Titelbild (Emoji) und Kapitel für die Startseite */
    val cover: String = "📘",
    val chapter: String = "",
    /** „Kannst du das?“: was man nach der Lektion kann */
    val goals: List<String> = emptyList(),
    /** 💬 Aufgabe für den Alltag: ein echtes Gespräch nach der Lektion */
    val homework: String = "",
    /** 🧳 wichtige Sätze für den Urlaubs-Spickzettel */
    val travel: List<WordPair> = emptyList(),
    val steps: List<Step>,
    /** Zusätzliche, von Hand geschriebene Aufgaben für den Übungsmix */
    val exercises: List<Step> = emptyList(),
    /** Werkzeugkasten-Lektion: freigeschaltet nach dieser Lektion (0 = normale Lektion) */
    val after: Int = 0,
) {
    /** Werkzeugkasten-Lektionen haben die Nummern 101, 102, … */
    val isToolbox: Boolean get() = number > TOOLBOX_OFFSET

    /** „Lektion 7“ oder „Werkzeugkasten 2“ */
    val label: String get() = if (isToolbox) "Werkzeugkasten ${number - TOOLBOX_OFFSET}" else "Lektion $number"

    /**
     * Geschätzte Dauer aus dem Inhalt: jede Übungsart mit ihrem typischen Zeitbedarf,
     * Erklärungen und Dialoge nach Textlänge (Vorlesen etwa 12 Zeichen pro Sekunde).
     */
    val estimatedSeconds: Int get() = steps.sumOf { s ->
        when (s) {
            is Step.Section -> 4
            is Step.Explain -> 6 + s.segments.sumOf { it.text.length } / 12
            is Step.Vocab -> 8 + s.words.size * 7
            is Step.Practice -> 22
            is Step.Transform -> 26
            is Step.Build -> 30
            is Step.Gap -> 18
            is Step.Listen -> 20
            is Step.Match -> 35
            is Step.Quiz -> 18
            is Step.Discover -> 40
            is Step.Grammar -> 30
            is Step.Pattern -> 15 + s.count * 22
            is Step.Dialog -> 15 + s.lines.sumOf { 3 + it.es.length / 12 }
            is Step.Speak -> 90
            is Step.Respond -> 35
            is Step.Goals -> 20
        }
    }

    val estimatedMinutes: Int get() = ((estimatedSeconds + 30) / 60).coerceAtLeast(1)

    /** Kurz für Listen: „7“ oder „W2“ */
    val shortLabel: String get() = if (isToolbox) "W${number - TOOLBOX_OFFSET}" else "$number"

    val words: List<Word> get() = steps.filterIsInstance<Step.Vocab>().flatMap { it.words }

    /** Erster Übungssatz der Lektion, in dem die Vokabel vorkommt: für das Lernen im Zusammenhang. */
    fun exampleFor(word: Word): Step.Practice? {
        val head = AnswerMatcher.normalize(word.es.substringBefore(" / ").replace("…", " ")).trim()
        if (head.isEmpty()) return null
        return steps.filterIsInstance<Step.Practice>().firstOrNull { p ->
            val sentence = " " + AnswerMatcher.normalize(p.es) + " "
            sentence.contains(" $head ") && AnswerMatcher.normalize(p.es) != head
        }
    }
}

enum class Lang { DE, ES }

@Serializable
sealed class Step {
    /** Zwischenüberschrift, gliedert die Lektion. */
    @Serializable
    @SerialName("section")
    data class Section(val title: String, val text: String = "") : Step()

    /** Erklärung: abwechselnd deutsche und spanische Abschnitte, die vorgelesen werden. */
    @Serializable
    @SerialName("explain")
    data class Explain(val segments: List<Segment>, val badge: String? = null) : Step() {
        val isCulture: Boolean get() = badge == CULTURE_BADGE || badge == Language.current.passiveBadge
    }

    /** Neue Wörter; sie landen danach im Wiederholungsstapel. */
    @Serializable
    @SerialName("vocab")
    data class Vocab(val words: List<Word>) : Step()

    /** Kern der Methode: deutscher Satz → selbst auf Spanisch sagen → Lösung hören. */
    @Serializable
    @SerialName("practice")
    data class Practice(
        val de: String,
        val es: String,
        val alt: List<String> = emptyList(),
        val hint: String? = null,
        val note: String? = null,
        /** Wie die Aufgabe vorgelesen wird, wenn sie Deutsch und Zielsprache mischt (sonst wird [de] deutsch gelesen) */
        val say: List<Segment> = emptyList(),
    ) : Step() {
        val accepted: List<String> get() = listOf(es) + alt
    }

    /** Hörverstehen: kurzer Dialog. */
    @Serializable
    @SerialName("dialog")
    data class Dialog(
        val title: String,
        val intro: String = "",
        val voices: Map<String, String> = emptyMap(),
        val lines: List<Line>,
        /** Sprecher → Region ihrer Stimme, z. B. "Pablo" → "ES" */
        val regions: Map<String, String> = emptyMap(),
    ) : Step() {
        fun isFemale(speaker: String) = voices[speaker] == "f"
    }

    /** Satzbau: Wortkärtchen in die richtige Reihenfolge tippen. [extra] = Ablenkwörter. */
    @Serializable
    @SerialName("build")
    data class Build(
        val de: String,
        val es: String,
        val extra: List<String> = emptyList(),
        /** Diktat: Der Satz wird nur vorgespielt, die Übersetzung erst nach dem Prüfen gezeigt */
        val listen: Boolean = false,
    ) : Step()

    /** Paare finden: spanische und deutsche Wörter einander zuordnen. */
    @Serializable
    @SerialName("match")
    data class Match(val pairs: List<WordPair>) : Step()

    /** Hören und wählen: nur hören, dann die richtige Bedeutung antippen. */
    @Serializable
    @SerialName("listen")
    data class Listen(val es: String, val options: List<String>, val answer: Int, val region: String? = null) : Step()

    /** Lückentext: [es] enthält „___“ für die Lücke. */
    @Serializable
    @SerialName("gap")
    data class Gap(
        val de: String,
        val es: String,
        val options: List<String>,
        val answer: Int,
        val explanation: String = "",
    ) : Step() {
        val solved: String get() = es.replace(GAP, options[answer])
    }

    /** Antworten: eine Figur spricht dich an, du antwortest frei. */
    @Serializable
    @SerialName("respond")
    data class Respond(
        val situation: String,
        val speaker: String,
        val prompt: String,
        val accepted: List<String>,
        val female: Boolean = false,
        val tip: String = "",
    ) : Step()

    /** Entdecke das Muster: Beispiele ansehen, Regel selbst herausfinden. */
    @Serializable
    @SerialName("discover")
    data class Discover(
        val examples: List<WordPair>,
        val question: String,
        val options: List<String>,
        val answer: Int,
        val explanation: String = "",
    ) : Step()

    /**
     * Satzbaukasten: ein Muster mit Platzhaltern wie {getraenk}. Daraus entstehen jedes Mal
     * neue Sätze, die gesprochen werden. [formula] zeigt das Muster in Kurzform.
     */
    @Serializable
    @SerialName("pattern")
    data class Pattern(
        val title: String,
        val formula: String,
        val es: String,
        val de: String,
        val slots: Map<String, List<WordPair>>,
        val count: Int = 5,
    ) : Step()

    /** Erzähl mal: frei mehrere Sätze sprechen; die Checkliste zeigt, was schon vorkam. */
    @Serializable
    @SerialName("speak")
    data class Speak(val situation: String, val checks: List<Check>, val example: String) : Step()

    /**
     * Grammatik kompakt: kleine Tabelle, die ein entdecktes Muster festhält.
     * [speak] = Spalten, die beim Antippen einer Zeile vorgelesen werden (Spanisch).
     */
    @Serializable
    @SerialName("grammar")
    data class Grammar(
        val title: String,
        val header: List<String> = emptyList(),
        val rows: List<List<String>>,
        val note: String = "",
        val speak: List<Int> = listOf(0),
    ) : Step() {
        fun spoken(row: List<String>): String = speak.mapNotNull { row.getOrNull(it) }.joinToString(", ")
    }

    /** Kannst du das? Selbsteinschätzung zu den Zielen, z. B. im Rückblick. */
    @Serializable
    @SerialName("goals")
    data class Goals(val title: String, val items: List<String>) : Step()

    /**
     * Umbauen: ein spanischer Satz wird nach einer Anweisung abgewandelt,
     * z. B. „Sag es für gestern“: Hoy como arepa → Ayer comí arepa.
     * [de] = Bedeutung des Ergebnisses (wird mit der Lösung gezeigt).
     */
    @Serializable
    @SerialName("transform")
    data class Transform(
        val from: String,
        val task: String,
        val es: String,
        val de: String = "",
        val alt: List<String> = emptyList(),
        val hint: String? = null,
        /** Überschrift statt „🔄 Umbauen“, z. B. „❓ Frag danach“ */
        val label: String? = null,
    ) : Step() {
        val accepted: List<String> get() = listOf(es) + alt
    }

    /** Verständnisfrage. */
    @Serializable
    @SerialName("quiz")
    data class Quiz(
        val question: String,
        val options: List<String>,
        val answer: Int,
        val explanation: String = "",
    ) : Step()
}

/** Ein Abschnitt einer Erklärung: genau eines von [de] oder [es] ist gesetzt. */
@Serializable
/** [region]: Stimme einer Region der Zielsprache, z. B. "ES" für Spanien (siehe [LanguagePack.regionalVoices]) */
data class Segment(val de: String? = null, val es: String? = null, val region: String? = null) {
    val lang: Lang get() = if (es != null) Lang.ES else Lang.DE
    val text: String get() = es ?: de ?: ""
}

const val GAP = "___"

const val TOOLBOX_OFFSET = 100

/** Höchste Lektionsnummer der Hauptlektionen (für Prüfungen von Querverweisen) */
const val LAST_LESSON = 48

/** Abzeichen für Wissenswertes (Gesellschaft, Geschichte, Gepflogenheiten); zählt nicht als Lernstoff. */
const val CULTURE_BADGE = "🌎 Gut zu wissen"

@Serializable
data class Check(val label: String, val keywords: List<String>)

@Serializable
data class WordPair(val es: String, val de: String)

@Serializable
data class Word(val es: String, val de: String, val note: String? = null)

@Serializable
data class Line(val speaker: String, val es: String, val de: String)
