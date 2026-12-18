package ba.golkviz.game

import kotlin.random.Random

/**
 * Pravi pitanja iz tablice množenja, s pametnim ponavljanjem.
 *
 * @param tables tablice iz kojih se bira; broj koji se ponavlja bira se češće
 * @param typingTables tablice kod kojih dijete ponekad samo upisuje odgovor
 * @param stats dosadašnji pokušaji po računu: računi koje češće promaši dolaze češće
 * @param repetition koliko jako se teški računi ponavljaju (postavka roditelja)
 */
class MultiplicationGenerator(
    private val tables: List<Int>,
    private val typingTables: Set<Int> = emptySet(),
    private val stats: Map<String, FactStats> = emptyMap(),
    private val repetition: Repetition = Repetition.NORMAL,
    private val typingChance: Double = 0.5,
    private val random: Random = Random.Default,
) : QuestionGenerator {

    init {
        require(tables.isNotEmpty() && tables.all { it in 1..10 }) { "Tablice moraju biti 1–10" }
    }

    /** Svi mogući računi: (tablica, drugi činilac). Ista tablica dvaput u listi = dvaput više računa. */
    private val candidates: List<Pair<Int, Int>> = tables.flatMap { table -> (1..10).map { table to it } }

    override fun next(avoid: Set<String>): Question {
        val allowed = candidates.filter { (t, n) -> Fact(t, n).key !in avoid }.ifEmpty { candidates }
        val (table, other) = weightedPick(allowed)
        val fact = if (random.nextBoolean()) Fact(table, other) else Fact(other, table)
        return toQuestion(table, fact)
    }

    /** Nasumičan izbor gdje račun s težinom 3 ima tri puta veću šansu od računa s težinom 1. */
    private fun weightedPick(options: List<Pair<Int, Int>>): Pair<Int, Int> {
        val weights = options.map { (t, n) -> stats[Fact(t, n).key]?.weight(repetition.boost) ?: 1.0 }
        var roll = random.nextDouble() * weights.sum()
        options.forEachIndexed { i, option ->
            roll -= weights[i]
            if (roll < 0) return option
        }
        return options.last()
    }

    private fun toQuestion(table: Int, fact: Fact): Question {
        val typing = table in typingTables && random.nextDouble() < typingChance
        val options = (Distractors.forProduct(fact.a, fact.b, random = random) + fact.product)
            .shuffled(random)
        return Question(
            factKey = fact.key,
            text = "${fact.a} × ${fact.b} = ?",
            answer = fact.product.toString(),
            options = options.map { it.toString() },
            hint = Hints.forMultiplication(fact.a, fact.b),
            solution = "${fact.a} × ${fact.b} = ${fact.product}",
            mode = if (typing) AnswerMode.TYPING else AnswerMode.CHOICES,
        )
    }

    companion object {
        /** Generator prilagođen trenutnom napretku i dosadašnjim greškama djeteta. */
        fun forProgress(
            progress: Progress,
            stats: Map<String, FactStats> = emptyMap(),
            repetition: Repetition = Repetition.NORMAL,
            random: Random = Random.Default,
        ) = MultiplicationGenerator(progress.weightedTables(), progress.typingTables, stats, repetition, random = random)
    }
}

/** Jedan račun množenja. Ključ je isti za 7 × 8 i 8 × 7. */
data class Fact(val a: Int, val b: Int) {
    val product get() = a * b
    val key get() = "${minOf(a, b)}x${maxOf(a, b)}"
}
