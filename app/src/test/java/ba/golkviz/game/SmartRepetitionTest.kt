package ba.golkviz.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SmartRepetitionTest {

    @Test
    fun `tezina racuna`() {
        assertEquals(1.0, FactStats().weight(), 1e-9)                         // nov račun
        assertEquals(1.0, FactStats(attempts = 20, misses = 0).weight(), 1e-9) // savladan
        assertEquals(1.0 + 4.0 * 2 / 7, FactStats(5, 2).weight(), 1e-9)       // 7×8: 2 od 5 promašeno ≈ 2.1
        assertTrue(FactStats(100, 100).weight() < 5.0)                        // gornja granica
        // kad počne pogađati, težina opada
        assertTrue(FactStats(22, 2).weight() < FactStats(5, 2).weight())
    }

    /** Koliko puta se koji račun pojavi u n pitanja. */
    private fun counts(gen: QuestionGenerator, n: Int = 6000) =
        List(n) { gen.next().factKey }.groupingBy { it }.eachCount()

    @Test
    fun `cesto promasen racun dolazi cesce`() {
        // 7×9 i 7×6 su oba samo u tablici 7; 7×9 je često promašivan
        val stats = mapOf("7x9" to FactStats(attempts = 10, misses = 6))
        val c = counts(MultiplicationGenerator(listOf(7), stats = stats, random = Random(11)))
        val ratio = c.getValue("7x9").toDouble() / c.getValue("6x7")
        val expected = stats.getValue("7x9").weight() // = 3.0
        assertEquals(expected, ratio, 0.6)
    }

    @Test
    fun `bez statistike svi racuni podjednako`() {
        val c = counts(MultiplicationGenerator(listOf(7), random = Random(12)))
        assertEquals(10, c.size)
        assertTrue(c.toString(), c.values.all { it in 480..720 }) // očekivano 600 svaki
    }

    @Test
    fun `tezak racun ne dolazi zaredom ako je u listi za izbjegavanje`() {
        val stats = mapOf("7x9" to FactStats(attempts = 10, misses = 10))
        val gen = MultiplicationGenerator(listOf(7), stats = stats, random = Random(13))
        repeat(300) { assertTrue(gen.next(avoid = setOf("7x9")).factKey != "7x9") }
    }

    @Test
    fun `iskljuceno ponavljanje ignorise statistiku`() {
        val stats = mapOf("7x9" to FactStats(attempts = 10, misses = 10))
        val gen = MultiplicationGenerator(listOf(7), stats = stats, repetition = Repetition.OFF, random = Random(15))
        val c = counts(gen)
        assertTrue(c.toString(), c.values.all { it in 480..720 })
    }

    @Test
    fun `jako ponavljanje pojacava tezinu`() {
        val s = FactStats(attempts = 4, misses = 2)
        assertTrue(s.weight(Repetition.STRONG.boost) > s.weight(Repetition.NORMAL.boost))
        assertEquals(1.0, s.weight(Repetition.OFF.boost), 1e-9)
    }

    @Test
    fun `runda koristi statistiku preko napretka`() {
        val stats = mapOf("2x7" to FactStats(attempts = 8, misses = 8))
        val c = counts(MultiplicationGenerator.forProgress(Progress(), stats, random = Random(14)))
        // 2×7 (samo tablica 2) dolazi češće od 2×3 (isto samo tablica 2)
        assertTrue(c.toString(), c.getValue("2x7") > 2.5 * c.getValue("2x3"))
    }
}
