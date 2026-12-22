package ba.golkviz.game.music

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayingTest {

    @Test
    fun `melodije su bijele tipke c1 do c2, s razumnim trajanjima`() {
        assertEquals(Melodies.ALL.size, Melodies.ALL.map { it.id }.toSet().size)
        Melodies.ALL.forEach { m ->
            assertTrue(m.title, m.notes.size in 8..20)
            m.notes.forEach { n ->
                assertTrue("${m.title}: ${n.midi}", n.midi in 60..72 && Notes.isWhite(n.midi))
                assertTrue("${m.title}: ${n.beats}", n.beats in listOf(0.5, 1.0, 1.5, 2.0, 3.0, 4.0))
            }
        }
        // Blistaj zvijezdo: C C G G A A G
        assertEquals(listOf(60, 60, 67, 67, 69, 69, 67), Melodies.ALL.first { it.id == "zvijezda" }.notes.take(7).map { it.midi })
    }

    @Test
    fun `korak na linijama iz MIDI broja`() {
        assertEquals((0..7).toList(), listOf(60, 62, 64, 65, 67, 69, 71, 72).map { Melodies.stepOf(it) })
    }

    @Test
    fun `sviranje - tacne note idu dalje, pogresne se broje, oktava nije bitna`() {
        val melody = Melody("t", "Test", listOf(MelodyNote(60), MelodyNote(64), MelodyNote(67)))
        val p = MelodyPractice(melody)
        assertEquals(PressResult.WRONG, p.press(62))
        assertEquals(PressResult.CORRECT, p.press(60))
        assertEquals(PressResult.CORRECT, p.press(76))   // e2 umjesto e1: priznaje se
        assertEquals(PressResult.WRONG, p.press(66))     // crna tipka
        assertEquals(PressResult.FINISHED, p.press(67))
        assertEquals(2, p.mistakes)
        assertTrue(p.isFinished)
    }

    @Test
    fun `MIDI - note on, running status, note off i ostalo se preskace`() {
        val parser = MidiNoteParser()
        fun bytes(vararg b: Int) = ByteArray(b.size) { b[it].toByte() }
        // Note On c1 (kanal 1), pa running status: e1, pa "note on" s jačinom 0 (= note off)
        assertEquals(listOf(60, 64), parser.parse(bytes(0x90, 60, 100, 64, 90, 60, 0)))
        // Note Off, pedala (control change), clock usred poruke, pa Note On g1 na kanalu 3
        assertEquals(listOf(67), parser.parse(bytes(0x80, 60, 0, 0xB0, 64, 127, 0x92, 0xF8, 67, 80)))
        // Program change ima 1 bajt podataka; poslije njega Note On mora ponovo imati status
        assertEquals(listOf(69), parser.parse(bytes(0xC0, 5, 0x90, 69, 70)))
        // Poruka podijeljena u dva poziva (dešava se kod USB paketa)
        assertEquals(emptyList<Int>(), parser.parse(bytes(0x90, 71)))
        assertEquals(listOf(71), parser.parse(bytes(55)))
    }
}
