package ba.golkviz.game

/**
 * Napredak djeteta kroz tablice. Nepromjenjiv objekat (kao C# record):
 * [afterRound] vraća novi napredak, pa se lako sprema i testira.
 */
data class Progress(
    val level: Int = 0,
    val recentAccuracies: List<Double> = emptyList(),
) {
    init {
        require(level in TABLE_GROUPS.indices) { "Nepoznat nivo: $level" }
    }

    val unlockedTables: Set<Int> get() = TABLE_GROUPS.take(level + 1).flatten().toSet()

    /** Upravo otključane tablice: vježbaju se češće. */
    val newestTables: Set<Int> get() = TABLE_GROUPS[level]

    /** Savladane tablice (ranije grupe): kod njih dijete ponekad upisuje odgovor. */
    val typingTables: Set<Int> get() = TABLE_GROUPS.take(level).flatten().toSet()

    val isMaxLevel: Boolean get() = level == TABLE_GROUPS.lastIndex

    /** Lista za generator: najnovije tablice su u njoj dvaput, pa se biraju duplo češće. */
    fun weightedTables(): List<Int> = unlockedTables.toList() + newestTables

    /** Bilježi tačnost završene runde; nakon dovoljno dobrih rundi otvara sljedeću grupu. */
    fun afterRound(accuracy: Double): Progress {
        val history = (recentAccuracies + accuracy).takeLast(ROUNDS_TO_UNLOCK)
        val ready = history.size == ROUNDS_TO_UNLOCK && history.all { it >= UNLOCK_ACCURACY }
        return if (ready && !isMaxLevel) Progress(level = level + 1) else copy(recentAccuracies = history)
    }

    companion object {
        /** Redoslijed otključavanja: od najlakših tablica prema najtežim. */
        val TABLE_GROUPS: List<Set<Int>> = listOf(
            setOf(2, 5, 10),
            setOf(3, 4),
            setOf(6, 9),
            setOf(7, 8),
        )
        const val ROUNDS_TO_UNLOCK = 3
        const val UNLOCK_ACCURACY = 0.8
    }
}
