package ba.golkviz.game.music

import ba.golkviz.game.FactStats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class RhythmTest {

    @Test
    fun `trajanja i tekst dobi`() {
        assertEquals(4.0, RhythmSymbol.WHOLE.beats, 0.0)
        assertEquals(3.0, RhythmSymbol.DOTTED_HALF.beats, 0.0)
        assertEquals(1.0, RhythmSymbol.EIGHTH_PAIR.beats, 0.0)
        assertEquals(RhythmSymbol.QUARTER.beats, RhythmSymbol.QUARTER_REST.beats, 0.0) // pauza traje kao nota
        assertEquals("4 dobe", Beats.text(4.0))
        assertEquals("1 doba", Beats.text(1.0))
        assertEquals("½ dobe", Beats.text(0.5))
        assertEquals("1 + 2 + ½", Beats.sum(listOf(RhythmSymbol.QUARTER, RhythmSymbol.HALF, RhythmSymbol.EIGHTH)))
    }

    @Test
    fun `trajanje - naziv ili dobe, 4 razlicita odgovora`() {
        val gen = DurationGenerator(random = Random(1))
        repeat(500) {
            val q = gen.next()
            val symbol = q.rhythm!!.symbols.single()
            assertTrue(q.answer == symbol.title || q.answer == Beats.text(symbol.beats))
            assertEquals(4, q.options.toSet().size)
            assertTrue(q.answer in q.options)
            assertEquals("dur:${symbol.name}", q.factKey)
        }
    }

    @Test
    fun `takt uvijek tacno popunjen`() {
        val gen = MeasureGenerator(random = Random(2))
        for (beats in 2..4) repeat(300) {
            val m = gen.measure(beats)
            assertEquals(beats.toDouble(), m.sumOf { it.beats }, 0.0)
            if (beats != 4) assertFalse(RhythmSymbol.WHOLE in m) // cijela nota samo u 4/4
        }
    }

    @Test
    fun `mjera - odgovor je zbir dobi, bez oznake na slici`() {
        val gen = MeasureGenerator(random = Random(3))
        repeat(300) {
            val q = gen.next()
            val r = q.rhythm!!
            if (q.factKey != MeasureGenerator.FILL_KEY) {
                assertFalse(r.showTimeSignature)
                assertEquals("${r.symbols.sumOf { it.beats }.toInt()}/4", q.answer)
                assertEquals(listOf("2/4", "3/4", "4/4"), q.options)
            }
        }
    }

    @Test
    fun `dopuni takt - jedan jedini tacan odgovor`() {
        val gen = MeasureGenerator(random = Random(4))
        repeat(500) {
            val q = gen.next()
            if (q.factKey == MeasureGenerator.FILL_KEY) {
                val r = q.rhythm!!
                assertTrue(r.showTimeSignature)
                val missing = r.symbols[r.missingIndex!!]
                assertEquals(missing.title, q.answer)
                val have = r.symbols.filterIndexed { i, _ -> i != r.missingIndex }.sumOf { it.beats }
                assertEquals(r.beatsPerMeasure!! - have, missing.beats, 0.0)
                // samo jedan ponuđeni odgovor ima tačno toliko dobi
                val byTitle = RhythmSymbol.entries.associateBy { it.title }
                assertEquals(1, q.options.count { byTitle.getValue(it).beats == missing.beats })
                assertEquals(4, q.options.toSet().size)
            }
        }
    }

    @Test
    fun `cesto promasena mjera dolazi cesce`() {
        val stats = mapOf("takt:3/4" to FactStats(attempts = 10, misses = 6))
        val c = List(6000) { MeasureGenerator(stats, random = Random(it)).next().factKey }.groupingBy { it }.eachCount()
        assertEquals(3.0, c.getValue("takt:3/4").toDouble() / c.getValue("takt:2/4"), 0.6)
        assertNotNull(c["takt:fill"])
    }
}
