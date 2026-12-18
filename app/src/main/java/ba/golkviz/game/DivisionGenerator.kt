package ba.golkviz.game

import kotlin.random.Random

/**
 * Dijeljenje kao obrnuto množenje: iz 7 × 8 = 56 nastaje 56 : 8 = ?
 * Djelilac je tablica koju dijete uči, a rezultat je 1–10, pa uvijek ide "bez ostatka".
 *
 * @param tables tablice (djelioci); broj koji se ponavlja bira se češće
 * @param typingTables tablice kod kojih dijete ponekad samo upisuje odgovor
 * @param stats dosadašnji pokušaji po računu (ključ npr. "56:8"): teži dolaze češće
 */
class DivisionGenerator(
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

    /** Svi mogući računi: (djelilac, rezultat). */
    private val candidates: List<Pair<Int, Int>> = tables.flatMap { divisor -> (1..10).map { divisor to it } }

    override fun next(avoid: Set<String>): Question {
        val allowed = candidates.filter { (d, q) -> key(d, q) !in avoid }.ifEmpty { candidates }
        val (divisor, quotient) = random.weightedPick(allowed) { (d, q) ->
            stats[key(d, q)]?.weight(repetition.boost) ?: 1.0
        }
        val dividend = divisor * quotient
        val typing = divisor in typingTables && random.nextDouble() < typingChance
        val options = (Distractors.forQuotient(quotient, divisor, random = random) + quotient).shuffled(random)

        return Question(
            factKey = key(divisor, quotient),
            text = "$dividend : $divisor = ?",
            answer = quotient.toString(),
            options = options.map { it.toString() },
            hint = Hints.forDivision(dividend, divisor),
            solution = "$dividend : $divisor = $quotient",
            mode = if (typing) AnswerMode.TYPING else AnswerMode.CHOICES,
        )
    }

    companion object {
        /** Ključ za statistiku: "56:8". */
        fun key(divisor: Int, quotient: Int) = "${divisor * quotient}:$divisor"

        fun forProgress(
            progress: Progress,
            stats: Map<String, FactStats> = emptyMap(),
            repetition: Repetition = Repetition.NORMAL,
            random: Random = Random.Default,
        ) = DivisionGenerator(progress.weightedTables(), progress.typingTables, stats, repetition, random = random)
    }
}
