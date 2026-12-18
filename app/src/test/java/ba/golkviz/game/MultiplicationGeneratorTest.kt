package ba.golkviz.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MultiplicationGeneratorTest {

    private fun questions(gen: QuestionGenerator, n: Int = 500) = List(n) { gen.next() }

    @Test
    fun `odgovor je tacan proizvod`() {
        val gen = MultiplicationGenerator(listOf(2, 5, 10), random = Random(1))
        questions(gen).forEach { q ->
            val (a, b) = q.text.removeSuffix(" = ?").split(" × ").map { it.toInt() }
            assertEquals((a * b).toString(), q.answer)
            assertEquals("$a × $b = ${a * b}", q.solution)
        }
    }

    @Test
    fun `cetiri razlicita ponudjena odgovora s tacnim medju njima`() {
        val gen = MultiplicationGenerator((1..10).toList(), random = Random(2))
        questions(gen).forEach { q ->
            assertEquals(4, q.options.size)
            assertEquals(4, q.options.toSet().size)
            assertTrue(q.answer in q.options)
            assertTrue(q.options.all { it.toInt() > 0 })
        }
    }

    @Test
    fun `pitanja samo iz otkljucanih tablica`() {
        val gen = MultiplicationGenerator(listOf(2, 5, 10), random = Random(3))
        questions(gen).forEach { q ->
            val (a, b) = q.factKey.split("x").map { it.toInt() }
            assertTrue(q.factKey, a in setOf(2, 5, 10) || b in setOf(2, 5, 10))
        }
    }

    @Test
    fun `izbjegava nedavna pitanja`() {
        val gen = MultiplicationGenerator(listOf(2), random = Random(4))
        val avoid = setOf("2x3", "2x4", "2x5")
        repeat(200) { assertTrue(gen.next(avoid).factKey !in avoid) }
    }

    @Test
    fun `unos broja samo za savladane tablice`() {
        val gen = MultiplicationGenerator(listOf(2, 7), typingTables = setOf(2), random = Random(5))
        val typed = questions(gen).filter { it.mode == AnswerMode.TYPING }
        assertTrue("treba biti bar nekih s unosom", typed.isNotEmpty())
        typed.forEach { assertTrue(it.factKey, "2" in it.factKey.split("x")) }
    }

    @Test
    fun `isti seed daje ista pitanja`() {
        val a = questions(MultiplicationGenerator(listOf(2, 5), random = Random(9)), 20)
        val b = questions(MultiplicationGenerator(listOf(2, 5), random = Random(9)), 20)
        assertEquals(a, b)
    }

    @Test
    fun `kljuc je isti za 7x8 i 8x7`() {
        assertEquals(Fact(7, 8).key, Fact(8, 7).key)
    }
}
