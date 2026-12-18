package ba.golkviz.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class RoundTest {

    /** Lažni generator: redom daje pitanja "1x1", "1x2", ... s odgovorom "ok". */
    private class FakeGenerator : QuestionGenerator {
        var count = 0
        override fun next(avoid: Set<String>): Question {
            count++
            return Question("1x$count", "Q$count", "ok", listOf("ok", "a", "b", "c"), "", "", AnswerMode.CHOICES)
        }
    }

    private fun newRound() = Round(FakeGenerator(), random = Random(0))

    @Test
    fun `pet tacnih zavrsava rundu`() {
        val round = newRound()
        repeat(5) {
            assertTrue(round.answer("ok") is AnswerResult.Goal)
            if (!round.isFinished) round.next()
        }
        assertTrue(round.isFinished)
        assertEquals(1.0, round.accuracy, 0.0)
    }

    @Test
    fun `netacan odgovor nije kraj i ne daje gol`() {
        val round = newRound()
        assertTrue(round.answer("pogresno") is AnswerResult.Miss)
        assertEquals(0, round.goals)
        assertFalse(round.isFinished)
    }

    @Test
    fun `pogresno pitanje se vraca nakon dva druga`() {
        val round = newRound()
        val missed = round.current.factKey
        round.answer("x"); round.next()
        val asked = mutableListOf<String>()
        repeat(3) {
            asked += round.current.factKey
            round.answer("ok"); round.next()
        }
        assertEquals(listOf(false, false, true), asked.map { it == missed })
    }

    @Test
    fun `svaka greska se popravi prije kraja runde`() {
        val round = newRound()
        val missed = mutableSetOf<String>()
        // Prva tri pitanja pogrešno, zatim sve tačno do kraja
        repeat(3) { missed += round.current.factKey; round.answer("x"); round.next() }
        val laterAsked = mutableListOf<String>()
        while (!round.isFinished) {
            laterAsked += round.current.factKey
            round.answer("ok")
            if (!round.isFinished) round.next()
        }
        assertTrue(laterAsked.containsAll(missed))
        assertEquals(8, round.attempts.size)
        assertEquals(5.0 / 8, round.accuracy, 1e-9)
    }

    @Test
    fun `odgovor ne zavisi od razmaka i velicine slova`() {
        val q = Question("k", "t", "56", emptyList(), "", "", AnswerMode.TYPING)
        assertTrue(q.isCorrect(" 56 "))
        assertTrue(Question("k", "t", "Are", emptyList(), "", "", AnswerMode.TYPING).isCorrect("are"))
    }
}
