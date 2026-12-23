package ba.golkviz.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class MatchesTest {
    private val next = Matches.NEXT

    @Test
    fun `sljedeca utakmica je BiH - Danska 25 3 2027`() {
        assertEquals("BiH – Danska", next.title)
        assertEquals(LocalDate.of(2027, 3, 25), next.date)
        assertEquals("20:45", next.time)
    }

    @Test
    fun `kartica Next se vidi do dana utakmice pa nestane`() {
        assertTrue(next.isUpcoming(LocalDate.of(2026, 12, 23)))
        assertTrue(next.isUpcoming(LocalDate.of(2027, 3, 25)))
        assertFalse(next.isUpcoming(LocalDate.of(2027, 3, 26)))
    }

    @Test
    fun `odbrojavanje i padez`() {
        assertEquals("Još 92 dana", Matches.countdown(next, LocalDate.of(2026, 12, 23)))
        assertEquals("Još 21 dan", Matches.countdown(next, LocalDate.of(2027, 3, 4)))
        assertEquals("Još 11 dana", Matches.countdown(next, LocalDate.of(2027, 3, 14)))
        assertEquals("Sutra! ⚽", Matches.countdown(next, LocalDate.of(2027, 3, 24)))
        assertEquals("Danas! ⚽", Matches.countdown(next, LocalDate.of(2027, 3, 25)))
    }
}
