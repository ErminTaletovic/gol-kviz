package ba.golkviz.game.english

import ba.golkviz.game.AnswerMode
import ba.golkviz.game.FactStats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class EnglishGeneratorsTest {

    @Test
    fun `to be - odgovor odgovara subjektu`() {
        val gen = ToBeGenerator(random = Random(1))
        repeat(500) {
            val q = gen.next()
            val person = ToBeGenerator.SUBJECTS.single { ToBeGenerator.key(it) == q.factKey }
            assertTrue(q.text.startsWith(person.english + " ___ "))
            assertEquals(person.be, q.answer)
            assertEquals(q.text.replace("___", q.answer), q.solution)
            assertEquals(ToBeGenerator.FORMS.toSet(), q.options.toSet())
            assertEquals(AnswerMode.CHOICES, q.mode)
        }
    }

    @Test
    fun `to be - pravila`() {
        val be = ToBeGenerator.SUBJECTS.associate { it.english to it.be }
        assertEquals("am", be["I"])
        assertEquals("are", be["You"])
        assertEquals(listOf("is", "is", "is"), listOf(be["He"], be["She"], be["It"]))
        assertEquals("are", be["My sister and I"])
        assertEquals("is", be["Our team"])
    }

    @Test
    fun `to be - pomoc na bosanskom bez greske`() {
        val gen = ToBeGenerator(random = Random(2)) // jedan generator, pa svako pitanje bude novo
        val q = generateSequence { gen.next() }.take(1000).first { it.factKey == "be:she" }
        assertEquals("She = ona → jedna osoba ili stvar → is", q.hint)
    }

    @Test
    fun `mnozina - tacan odgovor, 4 razlicita ponudjena, pomoc s prevodom`() {
        val gen = PluralGenerator(random = Random(3))
        repeat(500) {
            val q = gen.next()
            val noun = PluralGenerator.NOUNS.single { PluralGenerator.key(it) == q.factKey }
            assertEquals(noun.plural, q.answer)
            assertEquals("one ${noun.singular} → two ___", q.text)
            assertEquals(4, q.options.toSet().size)
            assertTrue(q.answer in q.options)
            assertTrue(q.hint.endsWith("(${noun.singular} = ${noun.bosnian})"))
        }
    }

    @Test
    fun `mnozina - primjeri pravila`() {
        val plural = PluralGenerator.NOUNS.associate { it.singular to it.plural }
        assertEquals("boxes", plural["box"])
        assertEquals("babies", plural["baby"])
        assertEquals("toys", plural["toy"])
        assertEquals("knives", plural["knife"])
        assertEquals("children", plural["child"])
        assertEquals("fish", plural["fish"])
    }

    @Test
    fun `mnozina - cesto promasena rijec dolazi cesce`() {
        val stats = mapOf("pl:child" to FactStats(attempts = 10, misses = 6))
        val gen = PluralGenerator(stats, random = Random(4))
        val c = List(9000) { gen.next().factKey }.groupingBy { it }.eachCount()
        assertEquals(3.0, c.getValue("pl:child").toDouble() / c.getValue("pl:cat"), 0.6)
    }
}
