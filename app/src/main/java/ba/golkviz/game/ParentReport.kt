package ba.golkviz.game

/** Jedan red u listi najtežih računa. */
data class HardFact(val label: String, val attempts: Int, val misses: Int)

/** Brojke za roditeljski ekran, izračunate iz statistike po računu. */
object ParentReport {

    /** "7x8" → "7 × 8", "56:8" → "56 : 8" */
    fun label(key: String): String = key.replace("x", " × ").replace(":", " : ")

    /** Računi s najviše problema (po težini ponavljanja), samo oni s bar jednim promašajem. */
    fun hardestFacts(stats: Map<String, FactStats>, limit: Int = 8): List<HardFact> =
        stats.entries
            .filter { it.value.misses > 0 }
            .sortedWith(compareByDescending<Map.Entry<String, FactStats>> { it.value.weight() }.thenByDescending { it.value.misses })
            .take(limit)
            .map { (key, s) -> HardFact(label(key), s.attempts, s.misses) }

    /**
     * Tačnost (0.0–1.0) po tablici množenja 1–10; null ako tablica još nije vježbana.
     * Račun 7x8 se broji i u tablicu 7 i u tablicu 8.
     */
    fun tableAccuracy(stats: Map<String, FactStats>): Map<Int, Double?> =
        (1..10).associateWith { table ->
            val relevant = stats.filterKeys { key ->
                key.split("x").takeIf { it.size == 2 }?.mapNotNull { it.toIntOrNull() }?.contains(table) == true
            }.values
            val attempts = relevant.sumOf { it.attempts }
            if (attempts == 0) null else 1.0 - relevant.sumOf { it.misses }.toDouble() / attempts
        }

    /** Statistika samo za dijeljenje (ključevi "56:8") ili samo za množenje ("7x8"). */
    fun division(stats: Map<String, FactStats>) = stats.filterKeys { ':' in it }
    fun multiplication(stats: Map<String, FactStats>) = stats.filterKeys { 'x' in it }

    /** Ukupno odgovora i udio tačnih (null ako još nema odgovora). */
    fun overall(stats: Map<String, FactStats>): Pair<Int, Double?> {
        val attempts = stats.values.sumOf { it.attempts }
        val misses = stats.values.sumOf { it.misses }
        return attempts to (if (attempts == 0) null else 1.0 - misses.toDouble() / attempts)
    }
}
