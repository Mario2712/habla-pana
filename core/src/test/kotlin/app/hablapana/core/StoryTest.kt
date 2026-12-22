package app.hablapana.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class StoryTest {
    private val stories by lazy {
        val dir = File(System.getProperty("contentDir") ?: error("contentDir nicht gesetzt")).parentFile.resolve("stories")
        dir.listFiles { f -> f.extension == "json" }!!.sortedBy { it.name }.map { f ->
            runCatching { Content.json.decodeFromString(Story.serializer(), f.readText()) }
                .getOrElse { throw AssertionError("${f.name} ist fehlerhaft: ${it.message}", it) }
        }
    }

    @Test fun `Geschichten sind gültig, eine pro Kapitel`() {
        assertEquals(10, stories.size)
        val problems = stories.flatMap { Stories.validate(it) }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
        assertEquals(stories.size, stories.map { it.after }.toSet().size)
    }

    @Test fun `jede Figur hat eine Stimme`() {
        stories.forEach { s -> s.lines.forEach { l -> assertTrue("${s.id}: ${l.speaker}", l.speaker in s.voices) } }
    }
}
