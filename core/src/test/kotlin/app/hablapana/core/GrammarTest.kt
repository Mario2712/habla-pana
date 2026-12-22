package app.hablapana.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.random.Random

class GrammarTest {
    private val dir by lazy { File(System.getProperty("contentDir") ?: error("contentDir nicht gesetzt")).parentFile.resolve("grammar") }
    private val book by lazy { Content.json.decodeFromString(VerbBook.serializer(), dir.resolve("verbs.json").readText()) }
    private val topics by lazy {
        Content.json.decodeFromString(kotlinx.serialization.builtins.ListSerializer(GrammarTopic.serializer()), dir.resolve("topics.json").readText())
    }

    private fun form(inf: String, tense: String, i: Int) = book.verbs.first { it.infinitive == inf }.forms.getValue(tense)[i]

    @Test fun `25 Verben mit allen Formen`() {
        assertEquals(25, book.verbs.size)
        assertEquals(5, book.persons.size)
        book.verbs.forEach { v ->
            book.tenses.forEach { t ->
                val f = v.forms[t.id] ?: error("${v.infinitive}: ${t.id} fehlt")
                assertEquals("${v.infinitive}/${t.id}", if (t.id.startsWith("imperativo")) 1 else 5, f.size)
                assertTrue(f.all { it.isNotBlank() })
            }
        }
    }

    @Test fun `Stichproben bekannter Formen`() {
        assertEquals("tuvimos", form("tener", "indefinido", 3))
        assertEquals("iba", form("ir", "imperfecto", 0))
        assertEquals("podré", form("poder", "futuro", 0))
        assertEquals("podría", form("poder", "condicional", 0))
        assertEquals("haríamos", form("hacer", "condicional", 3))
        assertEquals("serían", form("ser", "condicional", 4))
        assertEquals("pidió", form("pedir", "indefinido", 2))
        assertEquals("empecé", form("empezar", "indefinido", 0))
        assertEquals("busque", form("buscar", "subjuntivo", 0))
        assertEquals("sé", form("ser", "imperativo_tu", 0))
        assertEquals("haga", form("hacer", "imperativo_usted", 0))
        assertEquals("duermen", form("dormir", "presente", 4))
        assertEquals("conozco", form("conocer", "presente", 0))
        assertEquals("hablábamos", form("hablar", "imperfecto", 3))
        assertEquals("vivieron", form("vivir", "indefinido", 4))
    }

    @Test fun `Themen sind gültig`() {
        assertEquals(19, topics.size)
        val problems = topics.flatMap { Grammar.validate(it) }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    @Test fun `Abschnitte erscheinen erst nach ihrer Lektion`() {
        val future = topics.first { it.id == "zukunft" }
        assertEquals(10, future.after)
        assertEquals(34, future.complete)
        assertTrue(future.visibleBlocks(12).none { b -> b.rows.any { r -> r.contains("tendré") } })
        assertTrue(future.visibleBlocks(34).any { b -> b.rows.any { r -> r.contains("tendré") } })
        assertEquals(listOf(34), future.upcoming(12))
        topics.forEach { t -> assertTrue(t.id, t.visibleBlocks(t.after).isNotEmpty()) }
    }

    @Test fun `Trainer fragt nur Verben und Zeiten ab, die schon dran waren`() {
        assertTrue(ConjugationTrainer.round(book, 1, Random(3)).isEmpty() || ConjugationTrainer.round(book, 1, Random(3)).all { it.de.startsWith("estar") })
        val r = ConjugationTrainer.round(book, 7, Random(4), n = 30)
        val allowed = book.verbs.filter { it.lesson <= 7 }.map { it.infinitive }.toSet()
        assertTrue(r.all { it.de.substringBefore(" ·") in allowed })
    }

    @Test fun `Trainer fragt nur Zeiten ab, die schon dran waren`() {
        val early = ConjugationTrainer.round(book, 12, Random(1))
        assertEquals(ConjugationTrainer.ROUND, early.size)
        assertTrue(early.all { it.de.contains("Gegenwart") })
        val all = ConjugationTrainer.round(book, 40, Random(2), n = 40)
        assertEquals(4, all.map { it.de.substringAfterLast(" · ") }.toSet().size)
        assertTrue(all.all { p -> p.alt.first() == p.es.substringAfter(" ") })
    }

    @Test fun `Konjugationstrainer liest Verb und Person in der Zielsprache vor`() {
        val r = ConjugationTrainer.round(book, 48, kotlin.random.Random(1))
        assertTrue(r.isNotEmpty())
        r.forEach { p ->
            assertEquals(listOf(Lang.ES, Lang.ES, Lang.DE), p.say.map { it.lang })
            assertTrue(p.say[1].text, " / " !in p.say[1].text)
        }
    }
}
