package ba.golkviz.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class DistractorsTest {

    @Test
    fun `uvijek tri razlicita pozitivna netacna odgovora`() {
        for (a in 1..10) for (b in 1..10) {
            val d = Distractors.forProduct(a, b, random = Random(a * 10 + b))
            assertEquals("$a×$b", 3, d.toSet().size)
            assertTrue(d.none { it == a * b || it <= 0 })
        }
    }

    @Test
    fun `za 7x8 nudi susjedne redove tablice`() {
        val d = Distractors.forProduct(7, 8, random = Random(0))
        val near = setOf(63, 49, 64, 48, 65) // 7×9, 7×7, 8×8, 6×8, zamijenjene cifre
        assertTrue(d.toString(), d.all { it in near })
    }
}
