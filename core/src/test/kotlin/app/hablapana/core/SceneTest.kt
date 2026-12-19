package app.hablapana.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SceneTest {
    private val scenes by lazy {
        val dir = File(System.getProperty("contentDir") ?: error("contentDir nicht gesetzt")).parentFile.resolve("scenes")
        dir.listFiles { f -> f.extension == "json" }!!.sortedBy { it.name }.map { f ->
            runCatching { Content.json.decodeFromString(Scene.serializer(), f.readText()) }
                .getOrElse { throw AssertionError("${f.name} ist fehlerhaft: ${it.message}", it) }
        }
    }

    private val node = SceneNode("A", "¿Con leche o sin leche?", "Mit oder ohne Milch?", "…", listOf(
        SceneOption("Mit", listOf("con leche"), "Con leche, por favor.", next = "x"),
        SceneOption("Ohne", listOf("sin leche", "negro"), "Sin leche, gracias.", next = "y"),
        SceneOption("Ja", listOf("si"), "Sí.", next = "z"),
    ))

    @Test fun `erkennt die passende Antwort`() {
        assertEquals(0, Scenes.choose(node, listOf("con leche por favor")))
        assertEquals(1, Scenes.choose(node, listOf("Café negro, sin leche")))
        assertNull(Scenes.choose(node, listOf("quiero una silla")))
    }

    @Test fun `Stichwörter zählen nur als ganze Wörter, mit Stern auch als Wortanfang`() {
        val n = node.copy(options = listOf(SceneOption("Reservierung", listOf("reserv*"), "Tengo una reserva.", next = "x")))
        assertEquals(0, Scenes.choose(n, listOf("tengo una reservación")))
        assertNull(Scenes.choose(node.copy(options = node.options.drop(2)), listOf("sitio")))
    }

    @Test fun `es gibt Szenen, jede ist gültig`() {
        assertTrue(scenes.size >= 10)
        val problems = scenes.flatMap { Scenes.validate(it) }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
        assertEquals(scenes.size, scenes.map { it.id }.toSet().size)
        assertTrue(scenes.all { it.after in 1..LAST_LESSON })
    }

    @Test fun `jede Szene hat mindestens vier Antworten bis zum Ende`() {
        scenes.forEach { assertTrue("${it.id}: ${Scenes.turns(it)}", Scenes.turns(it) >= 4) }
    }
}
