package ba.golkviz.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ParentReportTest {

    private val stats = mapOf(
        "7x8" to FactStats(5, 3),
        "6x9" to FactStats(4, 1),
        "2x5" to FactStats(6, 0),
        "56:8" to FactStats(2, 1), // dijeljenje se ne broji u tablice množenja
    )

    @Test
    fun `najtezi racuni po redu, bez onih bez promasaja`() {
        val hardest = ParentReport.hardestFacts(stats)
        assertEquals(listOf("7 × 8", "56 : 8", "6 × 9"), hardest.map { it.label })
        assertEquals(HardFact("7 × 8", attempts = 5, misses = 3), hardest.first())
    }

    @Test
    fun `tacnost po tablici`() {
        val acc = ParentReport.tableAccuracy(stats)
        assertEquals(1.0 - 3.0 / 5, acc.getValue(7)!!, 1e-9)        // samo 7x8
        assertEquals(1.0 - 3.0 / 5, acc.getValue(8)!!, 1e-9)
        assertEquals(1.0, acc.getValue(2)!!, 1e-9)
        assertEquals(1.0, acc.getValue(5)!!, 1e-9)
        assertNull(acc.getValue(3))                                // još nije vježbana
    }

    @Test
    fun `ukupno`() {
        val (answers, accuracy) = ParentReport.overall(stats)
        assertEquals(17, answers)
        assertEquals(1.0 - 5.0 / 17, accuracy!!, 1e-9)
        assertNull(ParentReport.overall(emptyMap()).second)
    }
}
