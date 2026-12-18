package app.hablapana.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class EpisodeTest {
    private val lessons by lazy {
        val dir = File(System.getProperty("contentDir") ?: error("contentDir nicht gesetzt"))
        dir.listFiles { f -> f.extension == "json" }!!.sortedBy { it.name }.map { Content.parseLesson(it.readText()) }
    }

    @Test fun `Emojis und Symbole werden nicht vorgelesen`() {
        assertEquals("Typisch Venezuela", Episode.clean("🇻🇪 Typisch Venezuela"))
        assertEquals("Gut zu wissen", Episode.clean("🌎 Gut zu wissen"))
        assertEquals("Hoy como, Ayer comí", Episode.clean("Hoy como → Ayer comí"))
        assertEquals("venezolano, venezolana", Episode.clean("venezolano / venezolana"))
    }

    @Test fun `jede Lektion ergibt eine Hörlektion mit Übungen und ohne Emojis`() {
        for (lesson in lessons) {
            val cues = Episode.build(lesson)
            val prompts = cues.filterIsInstance<Cue.Prompt>()
            assertTrue("Lektion ${lesson.number}: zu wenig Übungen", prompts.size >= 15)
            val texts = cues.filterIsInstance<Cue.Say>().map { it.text } + prompts.flatMap { listOfNotNull(it.item.de, it.item.es, it.item.from) }
            texts.forEach { t ->
                assertTrue("Lektion ${lesson.number}: leerer Text", t.isNotBlank())
                assertFalse("Lektion ${lesson.number}: Symbol in „$t“",
                    t.codePoints().anyMatch { Character.getType(it) == Character.OTHER_SYMBOL.toInt() })
            }
        }
    }

    @Test fun `Umbau-Aufgaben behalten ihren Ausgangssatz`() {
        val cues = Episode.build(lessons.first { l -> l.steps.any { it is Step.Transform } })
        assertTrue(cues.filterIsInstance<Cue.Prompt>().any { it.item.from != null })
    }

    @Test fun `eine Hörlektion dauert etwa 15 bis 45 Minuten`() {
        for (lesson in lessons) {
            val min = RunPlan.minutes(Episode.build(lesson))
            assertTrue("Lektion ${lesson.number}: $min Minuten", min in 12..50)
        }
    }

    @Test fun `Satztraining mit Ansagen und schwierigen Wörtern`() {
        val items = (1..25).map { RunItem("de $it", "es $it") }
        val cues = RunPlan.cues(items, hard = listOf(RunItem("schwer", "difícil")))
        assertEquals(26, cues.count { it is Cue.Prompt })
        assertTrue(cues.any { it is Cue.Say && it.text.startsWith("Noch 16") })
        assertTrue(cues.any { it is Cue.Say && it.text.contains("schwierigen") })
    }
}
