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
    val steps: List<Step>,
) {
    val words: List<Word> get() = steps.filterIsInstance<Step.Vocab>().flatMap { it.words }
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
    data class Explain(val segments: List<Segment>) : Step()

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
    ) : Step() {
        fun isFemale(speaker: String) = voices[speaker] == "f"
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
data class Segment(val de: String? = null, val es: String? = null) {
    val lang: Lang get() = if (es != null) Lang.ES else Lang.DE
    val text: String get() = es ?: de ?: ""
}

@Serializable
data class Word(val es: String, val de: String, val note: String? = null)

@Serializable
data class Line(val speaker: String, val es: String, val de: String)
