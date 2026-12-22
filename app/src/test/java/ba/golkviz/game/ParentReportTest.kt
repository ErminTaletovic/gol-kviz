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
    fun `engleski kljucevi se ne mijesaju s matematikom`() {
        val mixed = stats + mapOf("be:she" to FactStats(3, 2), "pl:box" to FactStats(2, 1))
        assertEquals("to be: she", ParentReport.label("be:she"))
        assertEquals("množina: box", ParentReport.label("pl:box"))
        assertEquals("nota: g1", ParentReport.label("note:g1"))
        assertEquals("tipka: d1", ParentReport.label("key:d1"))
        assertEquals("trajanje: polovinka s tačkom", ParentReport.label("dur:DOTTED_HALF"))
        assertEquals("takt: mjera 3/4", ParentReport.label("takt:3/4"))
        assertEquals("takt: dopuni notu", ParentReport.label("takt:fill"))
        assertEquals("znak: povisilica", ParentReport.label("sign:SHARP"))
        assertEquals("sluh: susjedni tonovi", ParentReport.label("ear:step"))
        assertEquals("sviranje: Oda radosti (Beethoven)", ParentReport.label("play:oda"))
        assertEquals(setOf("7x8", "6x9", "2x5"), ParentReport.multiplication(mixed).keys)
        assertEquals(setOf("56:8"), ParentReport.division(mixed).keys)
        assertEquals(setOf("be:she", "pl:box"), ParentReport.english(mixed).keys)
        assertEquals(ParentReport.tableAccuracy(stats), ParentReport.tableAccuracy(mixed))
    }

    @Test
    fun `ukupno`() {
        val (answers, accuracy) = ParentReport.overall(stats)
        assertEquals(17, answers)
        assertEquals(1.0 - 5.0 / 17, accuracy!!, 1e-9)
        assertNull(ParentReport.overall(emptyMap()).second)
    }
}
