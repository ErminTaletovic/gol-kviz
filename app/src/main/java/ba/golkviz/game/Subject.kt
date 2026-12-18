package ba.golkviz.game

import kotlin.random.Random

/** Šta dijete vježba. Novi predmet (npr. engleski) = nova vrijednost + svoj QuestionGenerator. */
enum class Subject {
    MULTIPLICATION,
    DIVISION;

    /** Generator pitanja za ovaj predmet, prilagođen napretku i dosadašnjim greškama. */
    fun generator(
        progress: Progress,
        stats: Map<String, FactStats>,
        repetition: Repetition,
        random: Random = Random.Default,
    ): QuestionGenerator = when (this) {
        MULTIPLICATION -> MultiplicationGenerator.forProgress(progress, stats, repetition, random)
        DIVISION -> DivisionGenerator.forProgress(progress, stats, repetition, random)
    }
}
