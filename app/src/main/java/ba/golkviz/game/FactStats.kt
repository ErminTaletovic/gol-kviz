package ba.golkviz.game

/** Koliko je puta račun postavljen i koliko puta promašen (npr. 7x8: 5 pokušaja, 2 promašaja). */
data class FactStats(val attempts: Int = 0, val misses: Int = 0) {

    fun record(correct: Boolean) = FactStats(attempts + 1, if (correct) misses else misses + 1)

    /**
     * Pametno ponavljanje: koliko češće se račun postavlja.
     * 1.0 za nove i savladane račune, do skoro 5.0 za one koje često promaši.
     * "+ 2" u nazivniku znači da jedna slučajna greška ne digne težinu previše,
     * a kako dijete počne pogađati, težina sama opada.
     */
    val weight: Double get() = 1.0 + MAX_EXTRA_WEIGHT * misses / (attempts + 2.0)

    companion object {
        const val MAX_EXTRA_WEIGHT = 4.0
    }
}
