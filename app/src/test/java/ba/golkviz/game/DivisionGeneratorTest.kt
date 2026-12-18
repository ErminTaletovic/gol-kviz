package ba.golkviz.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class DivisionGeneratorTest {

    private fun parse(q: Question): Pair<Int, Int> {
        val (dividend, divisor) = q.text.removeSuffix(" = ?").split(" : ").map { it.toInt() }
        return dividend to divisor
    }

    @Test
    fun `odgovor je tacan kolicnik bez ostatka`() {
        val gen = DivisionGenerator(listOf(2, 5, 10, 7), random = Random(1))
        repeat(500) {
            val q = gen.next()
            val (dividend, divisor) = parse(q)
            assertEquals(0, dividend % divisor)
            assertEquals((dividend / divisor).toString(), q.answer)
            assertTrue(q.answer.toInt() in 1..10)
            assertEquals("$dividend : $divisor = ${q.answer}", q.solution)
            assertEquals("$dividend:$divisor", q.factKey)
        }
    }

    @Test
    fun `djelilac je uvijek otkljucana tablica`() {
        val gen = DivisionGenerator(listOf(2, 5, 10), random = Random(2))
        repeat(300) { assertTrue(parse(gen.next()).second in setOf(2, 5, 10)) }
    }

    @Test
    fun `cetiri razlicita pozitivna ponudjena odgovora`() {
        val gen = DivisionGenerator((1..10).toList(), random = Random(3))
        repeat(500) {
            val q = gen.next()
            assertEquals(4, q.options.toSet().size)
            assertTrue(q.answer in q.options)
            assertTrue(q.options.all { it.toInt() > 0 })
        }
    }

    @Test
    fun `cesto promaseno dijeljenje dolazi cesce`() {
        val stats = mapOf("63:7" to FactStats(attempts = 10, misses = 6))
        val gen = DivisionGenerator(listOf(7), stats = stats, random = Random(4))
        val c = List(6000) { gen.next().factKey }.groupingBy { it }.eachCount()
        assertEquals(3.0, c.getValue("63:7").toDouble() / c.getValue("42:7"), 0.6)
    }

    @Test
    fun `pomoc za dijeljenje ne otkriva rezultat`() {
        assertEquals("Pola od 14.", Hints.forDivision(14, 2))
        assertEquals("Sa 10: ukloni nulu s kraja broja 70.", Hints.forDivision(70, 10))
        assertEquals("Koji broj puta 8 daje 56? 8 × ? = 56 (pomoć: 8 × 5 = 40)", Hints.forDivision(56, 8))
        for (d in 3..9) for (q in 1..10) {
            val hint = Hints.forDivision(d * q, d)
            assertFalse("$d·$q: $hint", hint.endsWith("= $q") || hint.endsWith("= $q)"))
        }
    }

    @Test
    fun `netacni odgovori za dijeljenje`() {
        val d = Distractors.forQuotient(7, 8, random = Random(0))
        assertEquals(3, d.size)
        assertTrue(d.toString(), d.all { it in setOf(6, 8) || it in setOf(9, 5, 10) })
        assertEquals(3, Distractors.forQuotient(1, 1, random = Random(0)).toSet().size)
    }
}
