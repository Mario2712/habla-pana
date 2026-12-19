package app.hablapana.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class TrainingTest {
    @Test fun `Zahlwörter`() {
        assertEquals("veintiuno", SpanishNumbers.words(21))
        assertEquals("treinta y cuatro", SpanishNumbers.words(34))
        assertEquals("cien", SpanishNumbers.words(100))
        assertEquals("ciento veinte", SpanishNumbers.words(120))
        assertEquals("quinientos cincuenta", SpanishNumbers.words(550))
        assertEquals("mil doscientos cincuenta", SpanishNumbers.words(1250))
        assertEquals("veintiún mil", SpanishNumbers.words(21_000))
        assertEquals("dos mil veinte", SpanishNumbers.words(2020))
    }

    @Test fun `Höraufgaben haben drei verschiedene Antworten, eine richtig`() {
        val random = Random(5)
        listOf("precio", "hora", "fecha", "grande", "telefono").forEach { kind ->
            repeat(200) {
                val s = NumberDrills.make(kind, random)
                assertEquals("$kind: ${s.options}", 3, s.options.toSet().size)
                assertTrue(s.answer in s.options.indices)
                assertTrue(s.es.isNotBlank() && s.es.none { it.isDigit() })
            }
        }
    }

    @Test fun `Uhrzeiten werden richtig gesprochen`() {
        val r = Random(11)
        val all = (0 until 300).map { NumberDrills.make("hora", r) }
        val quarterTo = all.first { it.es.contains("menos cuarto") }
        assertTrue(quarterTo.options[quarterTo.answer].endsWith(":45"))
        val half = all.first { it.es.contains("y media") }
        assertTrue(half.options[half.answer].endsWith(":30"))
    }

    @Test fun `Zahlenarten werden nach Lektionen freigeschaltet`() {
        assertEquals(listOf("precio"), NumberDrills.kinds(5))
        assertEquals(5, NumberDrills.kinds(40).size)
    }
}

class DrillFilesTest {
    private val drills by lazy {
        val f = java.io.File(System.getProperty("contentDir") ?: error("contentDir nicht gesetzt")).parentFile.resolve("training/drills.json")
        Content.json.decodeFromString(kotlinx.serialization.builtins.ListSerializer(Drill.serializer()), f.readText())
    }

    @Test fun `Trainingsaufgaben sind gültig`() {
        val problems = drills.flatMapIndexed { i, d -> Content.checkStep(d.step, "Training ${i + 1} (${d.category})") }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
        assertTrue(drills.all { it.after in 1..LAST_LESSON })
        mapOf(Training.QUESTIONS to 40, Training.PERSONS to 35, Training.MISTAKES to 35).forEach { (c, min) ->
            assertTrue("$c: ${drills.count { it.category == c }}", drills.count { it.category == c } >= min)
        }
    }

    @Test fun `Runden enthalten nur Freigeschaltetes, der Mix nur Fragen und Personen`() {
        val r = Training.round(drills, Training.QUESTIONS, 5, Random(1))
        assertTrue(r.isNotEmpty() && r.size <= Training.ROUND)
        assertTrue(Training.unlocked(drills, Training.QUESTIONS, 5).all { it.after <= 5 })
        assertTrue(Training.asLesson(drills, 40).steps.none { it is Step.Quiz })
    }
}
