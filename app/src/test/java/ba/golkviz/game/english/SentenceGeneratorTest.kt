package ba.golkviz.game.english

import ba.golkviz.game.AnswerMode
import ba.golkviz.game.FactStats
import ba.golkviz.game.PenaltyShootout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SentenceGeneratorTest {

    @Test
    fun `rijeci su izmijesane, a slozene daju tacan odgovor`() {
        val gen = SentenceGenerator(random = Random(1))
        repeat(500) {
            val q = gen.next()
            val sentence = SentenceGenerator.SENTENCES.single { SentenceGenerator.key(it) == q.factKey }
            assertEquals(AnswerMode.ORDER, q.mode)
            assertEquals(sentence.words.sorted(), q.options.sorted())     // iste riječi
            assertNotEquals(sentence.words, q.options)                     // ali ne u tačnom redu
            assertTrue(q.isCorrect(sentence.words.joinToString(" ")))
            assertEquals(sentence.english, q.solution)
            assertTrue(q.hint.startsWith("Na bosanskom: "))
        }
    }

    @Test
    fun `rijeci bez interpunkcije`() {
        assertEquals(listOf("How", "old", "are", "you"), Sentence("How old are you?", "").words)
        assertEquals(listOf("I", "don't", "like", "rain"), Sentence("I don't like rain.", "").words)
    }

    @Test
    fun `pogresan red nije tacan`() {
        val q = SentenceGenerator(random = Random(2)).next()
        assertTrue(!q.isCorrect(q.options.joinToString(" ")))
    }

    @Test
    fun `cesto promasena recenica dolazi cesce`() {
        val hard = SentenceGenerator.SENTENCES.first()
        val stats = mapOf(SentenceGenerator.key(hard) to FactStats(attempts = 10, misses = 6))
        val gen = SentenceGenerator(stats, random = Random(3))
        val c = List(20000) { gen.next().factKey }.groupingBy { it }.eachCount()
        val other = SentenceGenerator.key(SentenceGenerator.SENTENCES.last())
        assertEquals(3.0, c.getValue(SentenceGenerator.key(hard)).toDouble() / c.getValue(other), 0.6)
    }

    @Test
    fun `u penal-seriji recenice ostaju slaganje, s vise vremena`() {
        val shootout = PenaltyShootout(SentenceGenerator(random = Random(4)))
        assertEquals(AnswerMode.ORDER, shootout.current.mode)
        assertEquals(PenaltyShootout.SECONDS_PER_SENTENCE, PenaltyShootout.secondsFor(shootout.current))
    }
}
