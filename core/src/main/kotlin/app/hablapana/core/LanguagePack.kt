package app.hablapana.core

/**
 * Sprachpaket: alles im Code, was von der Zielsprache abhängt.
 *
 * Für eine App in einer anderen Sprache wird eine neue Implementierung geschrieben (Vorlage: [Spanish])
 * und in [Language.current] eingetragen. Der Rest der App bleibt unverändert.
 * Die Inhalte (Lektionen, Szenen …) liegen in den JSON-Dateien, nicht hier.
 *
 * Konvention: [Lang.ES] und das Feld `es` in den Inhalten stehen für die Zielsprache, auch wenn sie nicht Spanisch ist.
 */
interface LanguagePack {
    // ---- Namen und Oberfläche (Erklärsprache Deutsch)
    /** „Spanisch“: für Sätze wie „Sag auf Spanisch“ */
    val name: String
    /** Überschrift der Stimmenwahl, z. B. „Spanische Stimme“ */
    val voiceTitle: String
    /** Hinweis, wenn keine Stimme der Zielsprache installiert ist */
    val voiceMissing: String
    /** Flagge vor „Hör zu“ im Lauf-Modus */
    val flag: String
    /** Die Figur, die durch den Kurs führt und erklärt */
    val mentor: String
    /** Beispielsätze zum Anhören der Stimmen in den Einstellungen */
    val sampleTarget: String
    val sampleGerman: String
    /** Abzeichen für Notizen zu einer Variante, die man nur verstehen soll (Spanisch: vosotros in Spanien) */
    val passiveBadge: String
    /** Kurze Ausrufe in der Zielsprache, die die Oberfläche einstreut */
    val phrases: Phrases

    // ---- Sprachausgabe und Spracherkennung
    /** Sprachcodes für die Stimme, beste zuerst (BCP 47) */
    val voiceLocales: List<String>
    /** Sprache der Stimmen, die zur Auswahl stehen (ISO 639), und bevorzugte Länder in Reihenfolge */
    val voiceLanguage: String
    val voiceCountries: List<String>
    /** Sprachcode für die Spracherkennung */
    val recognizerLocale: String
    /** Stimmen für Regionen, die man nur verstehen soll (Kürzel → Sprachcodes), z. B. "ES" → es-ES */
    val regionalVoices: Map<String, List<String>>

    // ---- Bewertung beim Sprechen (alles ohne Akzente, klein geschrieben)
    /** Subjektpronomen, die am Satzanfang nicht zählen (yo trabajo = trabajo) */
    val subjectPronouns: Set<String>
    /** Füllwörter, die am Satzanfang nicht zählen (bueno, pues …) */
    val fillers: Set<String>
    /** Wendungen, die überall ignoriert werden (por favor) */
    val ignoredPhrases: List<String>

    /** Zahl als Wort, 0 bis 999 999, wie die Spracherkennung sie als Ziffern liefern könnte */
    fun number(n: Int): String
    /** Uhrzeit, wie man sie sagt (3:15 → tres y cuarto), oder null für eine ungültige Zeit */
    fun clock(h: Int, m: Int): String?
    /** Ist ein Text (z. B. eine Überschrift) in der Zielsprache? Für die Wahl der Stimme. */
    fun looksLikeTarget(text: String): Boolean
}

/** Ausrufe in der Zielsprache für Rückmeldungen und Begrüßung. */
data class Phrases(
    val hello: String,
    val veryGood: String,
    val almost: String,
    val excellent: String,
    val perfect: String,
    val great: String,
    val good: String,
    val letsGo: String,
    val done: String,
    val morning: String,
    val afternoon: String,
    val evening: String,
)

/** Die Zielsprache dieser App. Die einzige Stelle, die für eine neue Sprache umgestellt wird. */
object Language {
    val current: LanguagePack = Spanish
}
