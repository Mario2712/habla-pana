package app.hablapana.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.random.Random

class ExercisesTest {
    private val lesson = Lesson(
        id = "t", number = 1, title = "T",
        steps = listOf(
            Step.Practice("Ich heiße Andrés.", "Me llamo Andrés."),
            Step.Practice("Andrés ist aus Acarigua.", "Andrés es de Acarigua."),
            Step.Practice("Ich möchte eine Arepa, bitte.", "Quiero una arepa, por favor."),
            Step.Practice("Bist du aus Caracas?", "¿Eres de Caracas?"),
            Step.Vocab(listOf(Word("hola", "hallo"), Word("gracias", "danke"), Word("pana", "Kumpel"), Word("sí", "ja"), Word("no", "nein"))),
        ),
        exercises = listOf(Step.Gap("Ich möchte eine Arepa.", "Quiero ___ arepa.", listOf("un", "una"), 1)),
    )

    @Test fun `Kärtchen ohne Satzzeichen, Eigennamen bleiben groß`() {
        val names = Exercises.names(lesson)
        assertEquals(listOf("eres", "de", "Caracas"), Exercises.tiles("¿Eres de Caracas?", names))
        assertEquals(listOf("Andrés", "es", "de", "Acarigua"), Exercises.tiles("Andrés es de Acarigua.", names))
        assertEquals(listOf("quiero", "una", "arepa", "por", "favor"), Exercises.tiles("Quiero una arepa, por favor.", names))
    }

    @Test fun `Reihenfolge wird ohne Satzzeichen geprüft`() {
        assertTrue(Exercises.isCorrectOrder(listOf("quiero", "una", "arepa", "por", "favor"), "Quiero una arepa, por favor."))
        assertFalse(Exercises.isCorrectOrder(listOf("una", "quiero", "arepa", "por", "favor"), "Quiero una arepa, por favor."))
    }

    @Test fun `Übungsmix enthält die eigenen Aufgaben und abwechslungsreiche Arten`() {
        val mix = Exercises.mix(lesson, Random(1))
        assertTrue(mix.any { it is Step.Gap })
        assertTrue(mix.any { it is Step.Build })
        assertTrue(mix.any { it is Step.Listen })
        assertTrue(mix.any { it is Step.Match })
        mix.filterIsInstance<Step.Listen>().forEach { assertTrue(it.answer in it.options.indices) }
    }

    @Test fun `Lückentext setzt die Lösung ein`() {
        assertEquals("Quiero una arepa.", (lesson.exercises.first() as Step.Gap).solved)
    }

    @Test fun `Übungsmix der echten Lektionen ist gültig`() {
        val dir = File(System.getProperty("contentDir") ?: return)
        dir.listFiles { f -> f.extension == "json" }!!.forEach { f ->
            val l = Content.parseLesson(f.readText())
            repeat(5) { seed ->
                val mix = Exercises.mix(l, Random(seed))
                assertTrue("${f.name}: Mix zu klein", mix.size >= 8)
                val problems = mix.flatMap { Content.validate(l.copy(steps = listOf(it), exercises = emptyList())) }
                    .filterNot { "zu wenig Übung" in it }
                assertTrue(problems.joinToString("\n"), problems.isEmpty())
            }
        }
    }
}
