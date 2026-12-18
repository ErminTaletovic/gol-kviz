package ba.golkviz.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class PenaltyShootoutTest {

    private fun newShootout() = PenaltyShootout(MultiplicationGenerator(listOf(2, 5, 10), typingTables = setOf(2, 5, 10), random = Random(1)))

    @Test
    fun `pet penala, tacni su golovi a isteklo vrijeme je odbrana`() {
        val s = newShootout()
        s.answer(s.current.answer); s.next()      // gol
        s.answer("999"); s.next()                  // odbrana
        s.timeout(); s.next()                      // isteklo vrijeme
        s.answer(s.current.answer); s.next()      // gol
        assertFalse(s.isFinished)
        s.answer(s.current.answer)                 // gol
        assertTrue(s.isFinished)
        assertEquals(listOf(true, false, false, true, true), s.results)
        assertEquals(3, s.scored)
    }

    @Test
    fun `penali su uvijek s ponudjenim odgovorima i bez ponavljanja zaredom`() {
        val s = newShootout()
        val keys = mutableListOf<String>()
        repeat(5) {
            assertEquals(AnswerMode.CHOICES, s.current.mode) // i kad bi inače bio upis
            keys += s.current.factKey
            s.answer(s.current.answer)
            if (!s.isFinished) s.next()
        }
        assertEquals(5, keys.toSet().size)
    }

    @Test(expected = IllegalStateException::class)
    fun `nema sestog penala`() {
        val s = newShootout()
        repeat(5) { s.timeout(); if (!s.isFinished) s.next() }
        s.timeout()
    }
}
