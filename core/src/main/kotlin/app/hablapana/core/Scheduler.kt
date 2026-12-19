package app.hablapana.core

import kotlinx.serialization.Serializable
import kotlin.math.max
import kotlin.math.roundToInt

/** Eine Karteikarte im Wiederholungsstapel. Tage zählen als Epoch-Day. */
@Serializable
data class Card(
    val id: String,
    val front: String,
    val back: String,
    val frontLang: Lang,
    val ease: Double = 2.5,
    val interval: Int = 0,
    val reps: Int = 0,
    val lapses: Int = 0,
    val due: Long = 0,
    /** Beispielsatz aus der Lektion (Spanisch und Deutsch), für das Lernen im Zusammenhang */
    val example: String? = null,
    val exampleDe: String? = null,
) {
    val isNew: Boolean get() = reps == 0 && lapses == 0
}

enum class Grade { AGAIN, HARD, GOOD, EASY }

/**
 * Wiederholungsplan nach dem SM-2-Prinzip, angepasst für Sprachen:
 * kürzere erste Abstände, sanftere Strafe bei „Schwer“.
 */
object Scheduler {
    const val MIN_EASE = 1.3

    fun review(card: Card, grade: Grade, today: Long): Card {
        if (grade == Grade.AGAIN) {
            return card.copy(
                ease = max(MIN_EASE, card.ease - 0.2),
                interval = 0,
                reps = 0,
                lapses = card.lapses + 1,
                due = today,
            )
        }
        val ease = when (grade) {
            Grade.HARD -> max(MIN_EASE, card.ease - 0.15)
            Grade.EASY -> card.ease + 0.15
            else -> card.ease
        }
        val interval = when (card.reps) {
            0 -> when (grade) { Grade.HARD -> 1; Grade.EASY -> 4; else -> 1 }
            1 -> when (grade) { Grade.HARD -> 2; Grade.EASY -> 6; else -> 3 }
            else -> {
                val factor = when (grade) { Grade.HARD -> 1.2; Grade.EASY -> ease * 1.3; else -> ease }
                max(card.interval + 1, (card.interval * factor).roundToInt())
            }
        }
        return card.copy(ease = ease, interval = interval, reps = card.reps + 1, due = today + interval)
    }

    /** Für jede Vokabel eine Karte in beide Richtungen. */
    fun cardsFor(word: Word, today: Long, example: Step.Practice? = null): List<Card> = listOf(
        Card(id = "w:${word.es}:es", front = word.es, back = word.de, frontLang = Lang.ES, due = today,
            example = example?.es, exampleDe = example?.de),
        Card(id = "w:${word.es}:de", front = word.de, back = word.es, frontLang = Lang.DE, due = today,
            example = example?.es, exampleDe = example?.de),
    )
}
