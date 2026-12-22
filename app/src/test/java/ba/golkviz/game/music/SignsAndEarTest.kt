package ba.golkviz.game.music

import ba.golkviz.game.FactStats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SignsAndEarTest {

    @Test
    fun `znakovi - nazivi i znacenja jedinstveni i dovoljno kratki`() {
        assertEquals(16, MusicSign.entries.size)
        assertEquals(MusicSign.entries.size, MusicSign.entries.map { it.title }.toSet().size)
        assertEquals(MusicSign.entries.size, MusicSign.entries.map { it.meaning }.toSet().size)
        MusicSign.entries.forEach { assertTrue("${it.meaning} je predugo", it.meaning.length <= 30) }
    }

    @Test
    fun `znak - naziv ili znacenje, netacni iz iste grupe kad ih ima`() {
        val gen = SignGenerator(random = Random(1))
        repeat(500) {
            val q = gen.next()
            val sign = q.sign!!
            assertTrue(q.answer == sign.title || q.answer == sign.meaning)
            assertEquals(4, q.options.toSet().size)
            assertTrue(q.answer in q.options)
            assertEquals("sign:${sign.name}", q.factKey)
            // grupa od 5 (dinamika) daje sve 3 netačne iz iste grupe
            if (sign.group == SignGroup.DYNAMICS) {
                val sameGroup = MusicSign.entries.filter { it.group == SignGroup.DYNAMICS }.flatMap { listOf(it.title, it.meaning) }
                assertTrue(q.options.all { it in sameGroup })
            }
        }
    }

    @Test
    fun `sluh - odgovor odgovara tonovima`() {
        val gen = EarGenerator(random = Random(2))
        repeat(1000) {
            val q = gen.next()
            val tones = q.listen!!
            assertTrue(tones.all { it in 60..72 })
            if (q.factKey == EarGenerator.MELODY) {
                assertEquals(3, tones.size)
                val (a, b, c) = tones
                val expected = when {
                    b > a && c > b -> "gore"
                    b < a && c < b -> "dolje"
                    b > a && c < b -> "gore pa dolje"
                    b < a && c > b -> "dolje pa gore"
                    else -> error("melodija bez smjera: $tones")
                }
                assertEquals(expected, q.answer)
            } else {
                assertEquals(2, tones.size)
                val expected = when {
                    tones[1] > tones[0] -> "viši"
                    tones[1] < tones[0] -> "niži"
                    else -> "isti"
                }
                assertEquals(expected, q.answer)
                // razmak u bijelim tipkama: koliko bijelih tipki ima od c1 do svakog tona
                val whiteIndex = tones.map { m -> (60..m).count { Notes.isWhite(it) } }
                val distance = kotlin.math.abs(whiteIndex[1] - whiteIndex[0])
                when (q.factKey) {
                    EarGenerator.SAME -> assertEquals(0, distance)
                    EarGenerator.STEP -> assertEquals(1, distance)
                    EarGenerator.LEAP -> assertTrue(distance >= 2)
                }
            }
        }
    }

    @Test
    fun `teski dio sluha dolazi cesce`() {
        val stats = mapOf(EarGenerator.STEP to FactStats(attempts = 10, misses = 6))
        val gen = EarGenerator(stats, random = Random(3))
        val c = List(8000) { gen.next().factKey }.groupingBy { it }.eachCount()
        assertEquals(3.0, c.getValue(EarGenerator.STEP).toDouble() / c.getValue(EarGenerator.SAME), 0.5)
    }
}
