package ba.golkviz.game

import kotlin.random.Random

/** Ishod jednog odgovora. */
sealed interface AnswerResult {
    val question: Question

    data class Goal(override val question: Question) : AnswerResult
    data class Miss(override val question: Question) : AnswerResult
}

/** Zapis jednog pokušaja; kasnije služi za pametno ponavljanje i roditeljski ekran. */
data class Attempt(val factKey: String, val correct: Boolean)

/**
 * Jedna runda: traje dok dijete ne da [goalsToWin] golova. Nema "pao si".
 *
 * Pogrešno pitanje se vraća nakon [retryGap] drugih pitanja. Pred kraj runde,
 * kad ostane onoliko golova koliko ima pogrešnih pitanja na čekanju, postavljaju
 * se samo ta pitanja, pa se svaka greška sigurno popravi prije pehara.
 *
 * Upotreba: [current] → [answer] → (ekran GOL!/promašaj) → [next] → ...
 */
class Round(
    private val generator: QuestionGenerator,
    val goalsToWin: Int = 5,
    private val retryGap: Int = 2,
    private val random: Random = Random.Default,
) {
    private class Retry(val question: Question, var waitFor: Int)

    private val retries = mutableListOf<Retry>()
    private val recentKeys = ArrayDeque<String>()
    private val _attempts = mutableListOf<Attempt>()

    var goals = 0
        private set

    var current: Question = pickNext()
        private set

    val attempts: List<Attempt> get() = _attempts
    val isFinished: Boolean get() = goals >= goalsToWin

    /** Udio tačnih odgovora u rundi (0.0–1.0); koristi se za otključavanje tablica. */
    val accuracy: Double
        get() = if (_attempts.isEmpty()) 0.0 else goals.toDouble() / _attempts.size

    fun answer(input: String): AnswerResult {
        check(!isFinished) { "Runda je završena" }
        val question = current
        val correct = question.isCorrect(input)
        _attempts += Attempt(question.factKey, correct)

        return if (correct) {
            goals++
            AnswerResult.Goal(question)
        } else {
            retries += Retry(question, waitFor = retryGap)
            AnswerResult.Miss(question)
        }
    }

    /** Prelazi na sljedeće pitanje (poziva se nakon ekrana GOL!/promašaj). */
    fun next() {
        check(!isFinished) { "Runda je završena" }
        current = pickNext()
    }

    private fun pickNext(): Question {
        val goalsLeft = goalsToWin - goals
        val due = retries.firstOrNull { it.waitFor <= 0 }
            ?: retries.firstOrNull()?.takeIf { goalsLeft <= retries.size }
        retries.forEach { it.waitFor-- }

        val question = if (due != null) {
            retries.remove(due)
            due.question.copy(options = due.question.options.shuffled(random))
        } else {
            generator.next(avoid = recentKeys.toSet() + retries.map { it.question.factKey })
        }

        recentKeys.addLast(question.factKey)
        if (recentKeys.size > RECENT_TO_AVOID) recentKeys.removeFirst()
        return question
    }

    private companion object {
        const val RECENT_TO_AVOID = 3
    }
}
