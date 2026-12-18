package ba.golkviz.game

import org.junit.Assert.assertEquals
import org.junit.Test

class ProgressTest {

    @Test
    fun `pocinje s tablicama 2, 5 i 10 bez unosa broja`() {
        val p = Progress()
        assertEquals(setOf(2, 5, 10), p.unlockedTables)
        assertEquals(emptySet<Int>(), p.typingTables)
    }

    @Test
    fun `tri dobre runde zaredom otvaraju sljedecu grupu`() {
        val p = Progress().afterRound(1.0).afterRound(0.85).afterRound(0.8)
        assertEquals(1, p.level)
        assertEquals(setOf(2, 5, 10, 3, 4), p.unlockedTables)
        assertEquals(setOf(2, 5, 10), p.typingTables)
        assertEquals(emptyList<Double>(), p.recentAccuracies)
    }

    @Test
    fun `losija runda prekida niz`() {
        val p = Progress().afterRound(1.0).afterRound(0.5).afterRound(1.0).afterRound(1.0)
        assertEquals(0, p.level)
        val q = p.afterRound(1.0)
        assertEquals(1, q.level)
    }

    @Test
    fun `najvisi nivo ostaje najvisi`() {
        var p = Progress(level = Progress.TABLE_GROUPS.lastIndex)
        repeat(5) { p = p.afterRound(1.0) }
        assertEquals(Progress.TABLE_GROUPS.lastIndex, p.level)
        assertEquals((2..10).toSet(), p.unlockedTables)
    }

    @Test
    fun `najnovije tablice su dvaput u listi za generator`() {
        val p = Progress(level = 1)
        assertEquals(2, p.weightedTables().count { it == 3 })
        assertEquals(1, p.weightedTables().count { it == 2 })
    }
}
