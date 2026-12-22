package ba.golkviz.game.music

import ba.golkviz.game.AnswerMode
import ba.golkviz.game.FactStats
import ba.golkviz.game.Question
import ba.golkviz.game.QuestionGenerator
import ba.golkviz.game.Repetition
import ba.golkviz.game.StaffNote
import ba.golkviz.game.weightedPick
import kotlin.random.Random

/**
 * Note na linijama (violinski ključ, c1–c2): nacrtana nota → izaberi naziv ili tapni tipku.
 * Oba načina se miješaju, jer pijanista mora i znati ime note i naći je na klavijaturi.
 * Statistika je po noti ("note:g1").
 */
class StaffGenerator(
    private val stats: Map<String, FactStats> = emptyMap(),
    private val repetition: Repetition = Repetition.NORMAL,
    private val naming: NoteNaming = NoteNaming.LETTERS,
    private val random: Random = Random.Default,
) : QuestionGenerator {

    private val steps = (Notes.LOWEST_STEP..Notes.HIGHEST_STEP).toList()

    override fun next(avoid: Set<String>): Question {
        val allowed = steps.filter { key(it) !in avoid }.ifEmpty { steps }
        val step = random.weightedPick(allowed) { stats[key(it)]?.weight(repetition.boost) ?: 1.0 }
        val name = Notes.name(step, naming)
        val hint = "Nota je ${Notes.position(step)}. ${Notes.staffMnemonic(naming)}"
        val solution = "Ovo je $name (${Notes.octaveName(step)})."

        return if (random.nextBoolean()) {
            Question(
                factKey = key(step),
                text = "Koja je ovo nota?",
                answer = name,
                options = (wrongNames(step).take(3) + name).shuffled(random),
                hint = hint,
                solution = solution,
                mode = AnswerMode.CHOICES,
                staffNote = StaffNote(step),
            )
        } else {
            Question(
                factKey = key(step),
                text = "Tapni ovu notu na klavijaturi!",
                answer = Notes.midi(step).toString(),
                options = emptyList(),
                hint = hint,
                solution = solution,
                mode = AnswerMode.KEYBOARD,
                staffNote = StaffNote(step),
            )
        }
    }

    /** Tipične greške: susjedna nota (linija ↔ praznina), pa dvije i tri dalje. */
    private fun wrongNames(step: Int): List<String> {
        val answer = Notes.name(step, naming)
        val near = listOf(step - 1, step + 1).shuffled(random) + listOf(step - 2, step + 2).shuffled(random) +
            listOf(step - 3, step + 3).shuffled(random)
        return near.map { Notes.name(Math.floorMod(it, 7), naming) }.filter { it != answer }.distinct()
    }

    companion object {
        fun key(step: Int) = "note:${Notes.octaveName(step)}"
    }
}
