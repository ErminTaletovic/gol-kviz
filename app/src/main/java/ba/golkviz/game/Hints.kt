package ba.golkviz.game

/**
 * Pomoć ispod pitanja: ne daje rezultat, nego pokazuje TRIK kako doći do njega.
 * Pravila idu od najlakših trikova prema općem razbijanju na "puta 5 + ostatak".
 */
object Hints {

    fun forMultiplication(a: Int, b: Int): String {
        val small = minOf(a, b)
        val big = maxOf(a, b)

        return when {
            small == 1 -> "Bilo koji broj puta 1 ostaje isti broj."
            a == 10 || b == 10 -> "Puta 10: dopiši nulu iza broja ${other(a, b, 10)}."
            small == 2 -> "Udvostruči: $big + $big"
            a == 5 || b == 5 -> {
                val n = other(a, b, 5)
                "Puta 5 je pola od puta 10: $n × 10 = ${n * 10}, a pola od toga je…"
            }
            a == 9 || b == 9 -> {
                val n = other(a, b, 9)
                "Puta 9 = puta 10 pa oduzmi jednom: $n × 10 − $n = ${n * 10} − $n"
            }
            small <= 4 -> List(small) { big }.joinToString(" + ")
            else -> "$small × 5 + $small × ${big - 5} = ${small * 5} + ${small * (big - 5)}"
        }
    }

    /** Za 7 × 10 i 10 × 7 vraća 7 (onaj drugi činilac). */
    private fun other(a: Int, b: Int, known: Int) = if (a == known) b else a
}
