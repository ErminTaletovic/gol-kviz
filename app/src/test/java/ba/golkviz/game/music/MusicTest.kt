package ba.golkviz.game.music

import ba.golkviz.game.AnswerMode
import ba.golkviz.game.FactStats
import ba.golkviz.game.StaffNote
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MusicTest {

    @Test
    fun `nazivi, oktave i MIDI brojevi`() {
        assertEquals((0..7).map { Notes.name(it, NoteNaming.LETTERS) }, listOf("C", "D", "E", "F", "G", "A", "H", "C"))
        assertEquals((0..7).map { Notes.name(it, NoteNaming.SOLFEGE) }, listOf("do", "re", "mi", "fa", "sol", "la", "si", "do"))
        assertEquals((0..7).map { Notes.octaveName(it) }, listOf("c1", "d1", "e1", "f1", "g1", "a1", "h1", "c2"))
        assertEquals((0..7).map { Notes.midi(it) }, listOf(60, 62, 64, 65, 67, 69, 71, 72))
        assertEquals(listOf(61, 63, 66, 68, 70), (60..72).filter { !Notes.isWhite(it) }) // crne tipke
    }

    @Test
    fun `note na linijama - tacni odgovori u oba nacina`() {
        val gen = StaffGenerator(random = Random(1))
        val modes = mutableSetOf<AnswerMode>()
        repeat(500) {
            val q = gen.next()
            val step = q.staffNote!!.step
            assertTrue(step in 0..7)
            modes += q.mode
            when (q.mode) {
                AnswerMode.CHOICES -> {
                    assertEquals(Notes.name(step, NoteNaming.LETTERS), q.answer)
                    assertEquals(4, q.options.toSet().size)
                    assertTrue(q.answer in q.options)
                }
                AnswerMode.KEYBOARD -> assertEquals(Notes.midi(step).toString(), q.answer)
                else -> error("neočekivan način: ${q.mode}")
            }
            assertEquals("note:${Notes.octaveName(step)}", q.factKey)
            assertEquals(Notes.midi(step), q.noteMidi())
        }
        assertEquals(setOf(AnswerMode.CHOICES, AnswerMode.KEYBOARD), modes)
    }

    @Test
    fun `do re mi nazivi`() {
        val gen = StaffGenerator(naming = NoteNaming.SOLFEGE, random = Random(2))
        val q = generateSequence { gen.next() }.take(500).first { it.mode == AnswerMode.CHOICES && it.staffNote == StaffNote(4) }
        assertEquals("sol", q.answer)
        assertTrue(q.options.all { it in listOf("do", "re", "mi", "fa", "sol", "la", "si") })
        assertTrue(q.hint.contains("mi · sol · si · re · fa"))
    }

    @Test
    fun `klavijatura - tapni notu, pomoc o crnim tipkama`() {
        val gen = KeyboardGenerator(random = Random(3))
        repeat(300) {
            val q = gen.next()
            assertEquals(AnswerMode.KEYBOARD, q.mode)
            val midi = q.answer.toInt()
            assertTrue(midi in 60..71 && Notes.isWhite(midi)) // c1–h1, bez c2 (dvosmisleno "C")
            assertNull(q.staffNote)
        }
        val d = generateSequence { gen.next() }.take(300).first { it.answer == "62" }
        assertEquals("Tapni D na klavijaturi!", d.text)
        assertEquals("Između dvije crne tipke.", d.hint)
        assertTrue(d.isCorrect("62"))
        assertFalse(d.isCorrect("64"))
    }

    @Test
    fun `cesto promasena nota dolazi cesce`() {
        val stats = mapOf("note:g1" to FactStats(attempts = 10, misses = 6))
        val gen = StaffGenerator(stats, random = Random(4))
        val c = List(8000) { gen.next().factKey }.groupingBy { it }.eachCount()
        assertEquals(3.0, c.getValue("note:g1").toDouble() / c.getValue("note:e1"), 0.5)
    }
}
