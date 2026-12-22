package ba.golkviz.game.zmajevi

import ba.golkviz.game.FactStats
import ba.golkviz.game.ParentReport
import ba.golkviz.game.Repetition
import ba.golkviz.game.Round
import ba.golkviz.game.Subject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ZmajeviTest {

    private val bank = ZmajeviBank.ALL

    @Test
    fun `banka je ispravna`() {
        assertEquals("id-jevi moraju biti jedinstveni", bank.size, bank.map { it.id }.toSet().size)
        bank.forEach { f ->
            assertTrue("${f.id}: bar 3 netačna", f.wrong.distinct().size >= 3)
            assertTrue("${f.id}: tačan odgovor ne smije biti među netačnim", f.answer !in f.wrong)
            assertTrue("${f.id}: pitanje završava upitnikom", f.question.endsWith("?"))
            assertTrue("${f.id}: objašnjenje kratko (${f.explain.length})", f.explain.length <= 75)
            assertTrue("${f.id}: pitanje kratko (${f.question.length})", f.question.length <= 75)
            (f.wrong + f.answer).forEach { assertTrue("${f.id}: odgovor '$it' predug", it.length <= 30) }
        }
    }

    @Test
    fun `svaka tema ima dovoljno pitanja za rundu`() {
        ZmajeviTopic.entries.forEach { t ->
            assertTrue("$t", bank.count { it.topic == t } >= 7)
        }
        assertTrue(bank.size >= 40)
    }

    @Test
    fun `pitanje ima 4 razlicita odgovora ukljucujuci tacan`() {
        val gen = ZmajeviGenerator(null, random = Random(1))
        repeat(200) {
            val q = gen.next()
            assertEquals(4, q.options.size)
            assertEquals(4, q.options.toSet().size)
            assertTrue(q.answer in q.options)
            assertTrue(q.factKey.startsWith("bih:"))
        }
    }

    @Test
    fun `tema daje samo svoja pitanja`() {
        ZmajeviTopic.entries.forEach { t ->
            val ids = bank.filter { it.topic == t }.map(ZmajeviGenerator::key).toSet()
            val gen = Subject.zmajevi(t).generator(ba.golkviz.game.Progress(), emptyMap(), Repetition.NORMAL, random = Random(2))
            repeat(50) { assertTrue(gen.next().factKey in ids) }
        }
    }

    @Test
    fun `promaseno pitanje dolazi cesce`() {
        val hard = ZmajeviGenerator.key(bank.first { it.id == "dzeko_caps" })
        val stats = mapOf(hard to FactStats(attempts = 4, misses = 4))
        val gen = ZmajeviGenerator(ZmajeviTopic.PLAYERS, stats, Repetition.STRONG, Random(3))
        val count = (1..1000).count { gen.next().factKey == hard }
        val fair = 1000 / bank.count { it.topic == ZmajeviTopic.PLAYERS }
        assertTrue("$count vs $fair", count > fair * 2)
    }

    @Test
    fun `runda se zavrsi s tacnim odgovorima`() {
        val round = Round(ZmajeviGenerator(null, random = Random(4)))
        while (!round.isFinished) {
            round.answer(round.current.answer)
            if (!round.isFinished) round.next()
        }
        assertEquals(round.goalsToWin, round.goals)
    }

    @Test
    fun `roditelj vidi pitanje i statistiku zmajeva`() {
        val key = "bih:stadium"
        assertTrue(ParentReport.label(key).startsWith("Zmajevi: Kako se zove stadion"))
        val stats = mapOf(key to FactStats(2, 1), "7x8" to FactStats(1, 0))
        assertEquals(setOf(key), ParentReport.zmajevi(stats).keys)
    }
}
