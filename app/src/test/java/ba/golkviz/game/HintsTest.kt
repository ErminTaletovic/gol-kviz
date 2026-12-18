package ba.golkviz.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class HintsTest {

    @Test
    fun `primjeri trikova`() {
        assertEquals("Udvostruči: 7 + 7", Hints.forMultiplication(2, 7))
        assertEquals("Puta 10: dopiši nulu iza broja 4.", Hints.forMultiplication(10, 4))
        assertEquals("Puta 9 = puta 10 pa oduzmi jednom: 6 × 10 − 6 = 60 − 6", Hints.forMultiplication(9, 6))
        assertEquals("8 + 8 + 8", Hints.forMultiplication(3, 8))
        assertEquals("7 × 5 + 7 × 3 = 35 + 21", Hints.forMultiplication(8, 7))
    }

    @Test
    fun `pomoc nikad ne otkriva rezultat direktno`() {
        for (a in 3..10) for (b in 3..10) {
            if (a == 10 || b == 10) continue // "dopiši nulu" je sam trik
            val hint = Hints.forMultiplication(a, b)
            assertFalse("$a×$b: $hint", hint.endsWith("= ${a * b}"))
        }
    }
}
