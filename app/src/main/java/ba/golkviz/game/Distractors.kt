package ba.golkviz.game

import kotlin.random.Random

/**
 * Netačni ponuđeni odgovori koji liče na prave greške djece,
 * da se ne može pogoditi samo zato što je ostalo "očito pogrešno".
 */
object Distractors {

    fun forProduct(a: Int, b: Int, count: Int = 3, random: Random = Random.Default): List<Int> {
        val answer = a * b

        // Najkorisnije greške: susjedni red tablice (7 × 7, 7 × 9) i zamijenjene cifre (56 → 65)
        val near = listOf(a * (b + 1), a * (b - 1), (a + 1) * b, (a - 1) * b, swapDigits(answer))
        // Rezerva: male greške u računanju
        val far = listOf(answer + 1, answer - 1, answer + 2, answer - 2, answer + 10, answer - 10)

        fun clean(list: List<Int?>) =
            list.filterNotNull().filter { it > 0 && it != answer }.distinct().shuffled(random)

        return (clean(near) + clean(far)).distinct().take(count)
    }

    /**
     * Za dijeljenje (56 : 8 = 7): susjedni rezultati (6, 8) i sam djelilac (8),
     * jer djeca često prepišu broj kojim dijele.
     */
    fun forQuotient(quotient: Int, divisor: Int, count: Int = 3, random: Random = Random.Default): List<Int> {
        fun clean(list: List<Int>) = list.filter { it > 0 && it != quotient }.distinct().shuffled(random)
        val near = clean(listOf(quotient + 1, quotient - 1, divisor))
        val far = clean(listOf(quotient + 2, quotient - 2, quotient + 3))
        return (near + far).distinct().take(count)
    }

    /** 56 → 65; za jednocifrene, brojeve s istim ciframa i one koji završavaju nulom vraća null. */
    private fun swapDigits(n: Int): Int? {
        if (n !in 10..99 || n % 10 == 0 || n / 10 == n % 10) return null
        return (n % 10) * 10 + n / 10
    }
}
