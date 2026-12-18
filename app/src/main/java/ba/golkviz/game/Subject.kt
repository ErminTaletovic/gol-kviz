package ba.golkviz.game

import ba.golkviz.game.english.PluralGenerator
import ba.golkviz.game.english.SentenceGenerator
import ba.golkviz.game.english.TimeGenerator
import ba.golkviz.game.english.ToBeGenerator
import kotlin.random.Random

/** Šta dijete vježba. Novi predmet (npr. engleski) = nova vrijednost + svoj QuestionGenerator. */
enum class Subject {
    MULTIPLICATION,
    DIVISION,
    ENGLISH_BE,
    ENGLISH_PLURAL,
    ENGLISH_TIME,
    ENGLISH_SENTENCES;

    /** Samo množenje otključava nove tablice. */
    val unlocksTables: Boolean get() = this == MULTIPLICATION

    /** Generator pitanja za ovaj predmet, prilagođen napretku i dosadašnjim greškama. */
    fun generator(
        progress: Progress,
        stats: Map<String, FactStats>,
        repetition: Repetition,
        random: Random = Random.Default,
    ): QuestionGenerator = when (this) {
        MULTIPLICATION -> MultiplicationGenerator.forProgress(progress, stats, repetition, random)
        DIVISION -> DivisionGenerator.forProgress(progress, stats, repetition, random)
        ENGLISH_BE -> ToBeGenerator(stats, repetition, random)
        ENGLISH_PLURAL -> PluralGenerator(stats, repetition, random)
        ENGLISH_TIME -> TimeGenerator(stats, repetition, random)
        ENGLISH_SENTENCES -> SentenceGenerator(stats, repetition, random)
    }
}
