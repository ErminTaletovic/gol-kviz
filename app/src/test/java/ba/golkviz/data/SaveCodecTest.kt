package ba.golkviz.data

import ba.golkviz.game.FactStats

import org.junit.Assert.assertEquals
import org.junit.Test

class SaveCodecTest {

    @Test
    fun `statistika ide u tekst i nazad bez gubitka`() {
        val stats = mapOf("7x8" to FactStats(5, 2), "6x9" to FactStats(3, 1))
        val text = SaveCodec.encodeStats(stats)
        assertEquals("7x8:5:2;6x9:3:1", text)
        assertEquals(stats, SaveCodec.decodeStats(text))
    }

    @Test
    fun `kljucevi s dvotackom (dijeljenje, engleski) se ne gube`() {
        val stats = mapOf(
            "56:8" to FactStats(3, 1),
            "be:she" to FactStats(4, 0),
            "pl:child" to FactStats(2, 2),
            "7x8" to FactStats(5, 2),
        )
        assertEquals(stats, SaveCodec.decodeStats(SaveCodec.encodeStats(stats)))
    }

    @Test
    fun `osteceni zapisi se preskacu`() {
        val decoded = SaveCodec.decodeStats("7x8:5:2;smece;6x9:a:1;:1:1;2x2:1:0")
        assertEquals(mapOf("7x8" to FactStats(5, 2), "2x2" to FactStats(1, 0)), decoded)
        assertEquals(emptyMap<String, FactStats>(), SaveCodec.decodeStats(""))
    }

    @Test
    fun `tacnost rundi ide u tekst i nazad`() {
        val values = listOf(1.0, 0.8333333333333334)
        assertEquals(values, SaveCodec.decodeAccuracies(SaveCodec.encodeAccuracies(values)))
        assertEquals(emptyList<Double>(), SaveCodec.decodeAccuracies(""))
    }

    @Test
    fun `statistika racuna broji promasaje`() {
        val s = FactStats().record(correct = false).record(correct = true)
        assertEquals(FactStats(attempts = 2, misses = 1), s)
    }
}
