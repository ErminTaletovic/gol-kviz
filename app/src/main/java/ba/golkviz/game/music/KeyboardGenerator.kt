package ba.golkviz.game.music

import ba.golkviz.game.AnswerMode
import ba.golkviz.game.FactStats
import ba.golkviz.game.Question
import ba.golkviz.game.QuestionGenerator
import ba.golkviz.game.Repetition
import ba.golkviz.game.weightedPick
import kotlin.random.Random

/**
 * Orijentacija na klavijaturi: "Tapni D!" (c1–h1). Pomoć objašnjava položaj prema crnim tipkama,
 * jer se po grupama od 2 i 3 crne tipke pijanista snalazi na cijeloj klavijaturi.
 * Statistika je po tipki ("key:d1").
 */
class KeyboardGenerator(
    private val stats: Map<String, FactStats> = emptyMap(),
    private val repetition: Repetition = Repetition.NORMAL,
    private val naming: NoteNaming = NoteNaming.LETTERS,
    private val random: Random = Random.Default,
) : QuestionGenerator {

    // c2 se ne pita posebno: "Tapni C" bi tada imalo dva tačna odgovora na ekranu
    private val steps = (0..6).toList()

    override fun next(avoid: Set<String>): Question {
        val allowed = steps.filter { key(it) !in avoid }.ifEmpty { steps }
        val step = random.weightedPick(allowed) { stats[key(it)]?.weight(repetition.boost) ?: 1.0 }
        val name = Notes.name(step, naming)
        return Question(
            factKey = key(step),
            text = "Tapni $name na klavijaturi!",
            answer = Notes.midi(step).toString(),
            options = emptyList(),
            hint = BLACK_KEY_HINTS[step],
            solution = "$name: ${BLACK_KEY_HINTS[step].replaceFirstChar { it.lowercase() }}",
            mode = AnswerMode.KEYBOARD,
        )
    }

    companion object {
        fun key(step: Int) = "key:${Notes.octaveName(step)}"

        /** Gdje je koja bijela tipka u odnosu na crne (2 crne pa 3 crne). */
        private val BLACK_KEY_HINTS = listOf(
            "Lijevo od dvije crne tipke.",
            "Između dvije crne tipke.",
            "Desno od dvije crne tipke.",
            "Lijevo od tri crne tipke.",
            "Između prve i druge od tri crne tipke.",
            "Između druge i treće od tri crne tipke.",
            "Desno od tri crne tipke.",
        )
    }
}
