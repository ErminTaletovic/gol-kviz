package ba.golkviz.game.english

import ba.golkviz.game.ClockFace
import ba.golkviz.game.FactStats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class TimeGeneratorTest {

    @Test
    fun `fraze za sva cetiri oblika`() {
        assertEquals("three o'clock", TimeGenerator.phrase(3, 0))
        assertEquals("quarter past three", TimeGenerator.phrase(3, 15))
        assertEquals("half past three", TimeGenerator.phrase(3, 30))
        assertEquals("quarter to four", TimeGenerator.phrase(3, 45))
        assertEquals("quarter to one", TimeGenerator.phrase(12, 45)) // preko 12
    }

    @Test
    fun `kazaljke - mala je izmedju brojeva`() {
        assertEquals(90f, ClockFace(3, 0).hourAngle, 0.01f)
        assertEquals(105f, ClockFace(3, 30).hourAngle, 0.01f)   // pola puta između 3 i 4
        assertEquals(180f, ClockFace(3, 30).minuteAngle, 0.01f)  // duga na 6
        assertEquals(352.5f, ClockFace(11, 45).hourAngle, 0.01f)
        assertEquals(15f, ClockFace(12, 30).hourAngle, 0.01f)
    }

    @Test
    fun `pitanje odgovara satu, 4 razlicita odgovora`() {
        val gen = TimeGenerator(random = Random(1))
        repeat(500) {
            val q = gen.next()
            val clock = q.clock!!
            assertEquals(TimeGenerator.phrase(clock.hour, clock.minute), q.answer)
            assertEquals("It's ${q.answer}.", q.solution)
            assertEquals(4, q.options.toSet().size)
            assertTrue(q.answer in q.options)
            assertTrue(q.factKey.startsWith("time:"))
        }
    }

    @Test
    fun `half past upozorava na bosansko pola`() {
        val gen = TimeGenerator(random = Random(2))
        val q = generateSequence { gen.next() }.take(1000).first { it.clock == ClockFace(3, 30) }
        assertTrue(q.hint, q.hint.contains("pola četiri"))
    }

    @Test
    fun `cesto promasen oblik dolazi cesce`() {
        val stats = mapOf("time:half" to FactStats(attempts = 10, misses = 6))
        val gen = TimeGenerator(stats, random = Random(3))
        val c = List(8000) { gen.next().factKey }.groupingBy { it }.eachCount()
        assertEquals(3.0, c.getValue("time:half").toDouble() / c.getValue("time:oclock"), 0.5)
    }

    @Test
    fun `fraze s 5 minuta`() {
        assertEquals("five past three", TimeGenerator.phrase(3, 5))
        assertEquals("ten past three", TimeGenerator.phrase(3, 10))
        assertEquals("twenty-five past three", TimeGenerator.phrase(3, 25))
        assertEquals("twenty-five to four", TimeGenerator.phrase(3, 35))
        assertEquals("twenty to four", TimeGenerator.phrase(3, 40))
        assertEquals("five to one", TimeGenerator.phrase(12, 55))
    }

    @Test
    fun `5 minuta tek kad su cetvrtine savladane`() {
        assertFalse(TimeGenerator.basicsMastered(emptyMap()))
        val good = mapOf("time:oclock" to FactStats(5, 0), "time:half" to FactStats(6, 1), "time:quarterto" to FactStats(5, 1))
        assertTrue(TimeGenerator.basicsMastered(good))                        // 16 odgovora, 87.5 %
        val weak = mapOf("time:half" to FactStats(16, 5))
        assertFalse(TimeGenerator.basicsMastered(weak))                       // 69 %

        val basicOnly = TimeGenerator(random = Random(5))
        repeat(300) { assertTrue(basicOnly.next().clock!!.minute in setOf(0, 15, 30, 45)) }

        val advanced = TimeGenerator(good, random = Random(6))
        val minutes = List(600) { advanced.next().clock!!.minute }.toSet()
        assertTrue(minutes.toString(), minutes.containsAll(listOf(5, 10, 20, 25, 35, 40, 50, 55)))
    }

    @Test
    fun `napredna pitanja - tacan odgovor, 4 razlicita, past i to zamjena medju ponudjenima`() {
        val gen = TimeGenerator(random = Random(7), advanced = true)
        repeat(500) {
            val q = gen.next()
            val c = q.clock!!
            assertEquals(TimeGenerator.phrase(c.hour, c.minute), q.answer)
            assertEquals(4, q.options.toSet().size)
            assertTrue(q.answer in q.options)
        }
    }
}
