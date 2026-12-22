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
    /** Nur verstehen: Formen einer anderen Variante (Spanisch: vosotros in Spanien), hören und in die eigene umbauen */
    const val PASSIVE = "spanien"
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
