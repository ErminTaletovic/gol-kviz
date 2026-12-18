package ba.golkviz.game

/**
 * Bonus penal-serija nakon pehara: [kicks] brzih pitanja s ponuđenim odgovorima.
 * Tačan odgovor na vrijeme = gol; netačan odgovor ili isteklo vrijeme = golman brani.
 * Nema ponavljanja ni kazne – samo zabava i brzina.
 *
 * Upotreba: [current] → [answer] ili [timeout] → (ekran gola/odbrane) → [next] → ...
 */
class PenaltyShootout(
    private val generator: QuestionGenerator,
    val kicks: Int = 5,
) {
    private val _results = mutableListOf<Boolean>()
    private val asked = mutableListOf<String>()

    /** Ishod svakog izvedenog penala, redom (true = gol). */
    val results: List<Boolean> get() = _results

    var current: Question = pick()
        private set

    val isFinished: Boolean get() = _results.size >= kicks
    val scored: Int get() = _results.count { it }

    /** Vraća true ako je gol. */
    fun answer(input: String): Boolean {
        check(!isFinished) { "Serija je završena" }
        val goal = current.isCorrect(input)
        _results += goal
        return goal
    }

    /** Isteklo vrijeme: golman je brži. */
    fun timeout() {
        check(!isFinished) { "Serija je završena" }
        _results += false
    }

    fun next() {
        check(!isFinished) { "Serija je završena" }
        current = pick()
    }

    /** Uvijek s ponuđenim odgovorima (brzina), bez nedavno postavljenih računa. */
    private fun pick(): Question {
        val question = generator.next(avoid = asked.takeLast(4).toSet()).copy(mode = AnswerMode.CHOICES)
        asked += question.factKey
        return question
    }

    companion object {
        const val SECONDS_PER_KICK = 10
    }
}
