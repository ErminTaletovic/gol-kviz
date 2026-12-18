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

    /** 56 → 65; za jednocifrene, brojeve s istim ciframa i one koji završavaju nulom vraća null. */
    private fun swapDigits(n: Int): Int? {
        if (n !in 10..99 || n % 10 == 0 || n / 10 == n % 10) return null
        return (n % 10) * 10 + n / 10
    }
}
