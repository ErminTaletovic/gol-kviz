package ba.golkviz.game

/** Koliko jako se ponavljaju teški računi. Roditelj bira u postavkama. */
enum class Repetition(val boost: Double) {
    OFF(0.0),
    NORMAL(4.0),
    STRONG(8.0),
}

/** Koliko je puta račun postavljen i koliko puta promašen (npr. 7x8: 5 pokušaja, 2 promašaja). */
data class FactStats(val attempts: Int = 0, val misses: Int = 0) {

    fun record(correct: Boolean) = FactStats(attempts + 1, if (correct) misses else misses + 1)

    /**
     * Pametno ponavljanje: koliko češće se račun postavlja.
     * 1.0 za nove i savladane račune, do skoro (1 + boost) za one koje često promaši.
     * "+ 2" u nazivniku znači da jedna slučajna greška ne digne težinu previše,
     * a kako dijete počne pogađati, težina sama opada.
     */
    fun weight(boost: Double = Repetition.NORMAL.boost): Double = 1.0 + boost * misses / (attempts + 2.0)
}
