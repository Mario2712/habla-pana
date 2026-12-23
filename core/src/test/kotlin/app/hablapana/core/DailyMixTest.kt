package app.hablapana.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.random.Random

class DailyMixTest {
    private val lessons by lazy {
        val dir = File(System.getProperty("contentDir") ?: error("contentDir nicht gesetzt"))
        dir.listFiles { f -> f.extension == "json" }!!.sortedBy { it.name }.map { Content.parseLesson(it.readText()) }
    }

    @Test fun `Fach steigt bei richtig, fällt bei falsch auf null`() {
        val s1 = ItemStat().after(true, 100)
        assertEquals(1, s1.box); assertEquals(102, s1.due)
        val s2 = s1.after(true, 102)
        assertEquals(2, s2.box); assertEquals(106, s2.due)
        val s3 = s2.after(false, 106)
        assertEquals(0, s3.box); assertEquals(107, s3.due); assertEquals(1, s3.wrong); assertEquals(3, s3.seen)
    }

    @Test fun `erster Mix hat die volle Größe und keine Doppelten`() {
        val mix = DailyMix.build(lessons.take(5), emptyMap(), 100, Random(3))
        assertEquals(DailyMix.SIZE, mix.size)
        assertEquals(mix.size, mix.map { it.key }.toSet().size)
        assertTrue(mix.all { it.lesson in 1..5 })
    }

    @Test fun `fällige Aufgaben kommen zuerst dran`() {
        val pool = DailyMix.pool(lessons.take(8))
        val due = pool.shuffled(Random(1)).take(5)
        val stats = due.associate { it.key to ItemStat(box = 1, due = 90, seen = 1, wrong = 1) } +
            pool.filter { it !in due }.associate { it.key to ItemStat(box = 3, due = 200, seen = 3) }
        val mix = DailyMix.build(lessons.take(8), stats, 100, Random(2))
        assertTrue(due.all { d -> mix.any { it.key == d.key } })
    }

    @Test fun `neue Aufgaben stammen bevorzugt aus den letzten Lektionen`() {
        val old = DailyMix.pool(lessons.take(10)).filter { it.lesson <= 7 }
        val stats = old.associate { it.key to ItemStat(box = 4, due = 500) }
        val mix = DailyMix.build(lessons.take(10), stats, 100, Random(5))
        assertTrue(mix.count { it.lesson >= 8 } >= DailyMix.SIZE / 3)
    }

    @Test fun `Mix enthält verschiedene Übungsarten`() {
        val mix = DailyMix.build(lessons.take(20), emptyMap(), 100, Random(9))
        assertTrue(mix.map { it.step::class }.toSet().size >= 3)
    }

    @Test fun `leise Geübtes kommt am nächsten Tag zuerst und zählt erst laut`() {
        val pool = DailyMix.pool(lessons.take(5))
        val task = pool.first { it.step is Step.Practice }
        var p = Progress().withQuietResult(task.key, SelfRating.KNEW, 100)
        assertTrue(task.key in p.quiet)
        assertEquals(101, p.items.getValue(task.key).due)
        assertEquals(0, p.items.getValue(task.key).wrong)
        // viele andere, ältere fällige Aufgaben: die leise geübte kommt trotzdem in den Mix
        val others = pool.filter { it.key != task.key }.take(30).associate { it.key to ItemStat(due = 90) }
        val mix = DailyMix.build(lessons.take(5), others + p.items, 101, Random(1), quiet = p.quiet)
        assertTrue(task.key in mix.map { it.key })
        assertTrue(task.key !in DailyMix.build(lessons.take(5), others + p.items, 101, Random(1)).map { it.key })
        p = p.withItemResult(task.key, true, 101)
        assertTrue(task.key !in p.quiet)
        assertEquals(1, Progress().withQuietResult(task.key, SelfRating.MISSED, 100).items.getValue(task.key).wrong)
    }
}
