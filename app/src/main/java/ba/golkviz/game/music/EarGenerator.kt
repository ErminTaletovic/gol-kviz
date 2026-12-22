package ba.golkviz.game.music

import ba.golkviz.game.AnswerMode
import ba.golkviz.game.FactStats
import ba.golkviz.game.Question
import ba.golkviz.game.QuestionGenerator
import ba.golkviz.game.Repetition
import ba.golkviz.game.weightedPick
import kotlin.random.Random

/**
 * Sluh: telefon odsvira tonove (bijele tipke c1–c2), dijete odgovara.
 * - dva tona: "viši", "niži" ili "isti"; mali skok (susjedna nota) je teži od velikog
 * - melodija od 3 tona: gore / dolje / gore pa dolje / dolje pa gore
 * Statistika: "ear:step" (susjedne), "ear:leap" (veći skok), "ear:same", "ear:melody".
 */
class EarGenerator(
    private val stats: Map<String, FactStats> = emptyMap(),
    private val repetition: Repetition = Repetition.NORMAL,
    private val random: Random = Random.Default,
) : QuestionGenerator {

    private val keys = listOf(STEP, LEAP, SAME, MELODY)

    override fun next(avoid: Set<String>): Question {
        val allowed = keys.filter { it !in avoid }.ifEmpty { keys }
        return when (random.weightedPick(allowed) { stats[it]?.weight(repetition.boost) ?: 1.0 }) {
            MELODY -> melody()
            SAME -> twoTones(0)
            STEP -> twoTones(if (random.nextBoolean()) 1 else -1)
            else -> twoTones((2..5).random(random) * (if (random.nextBoolean()) 1 else -1))
        }
    }

    /** Dva tona razmaknuta [distance] bijelih tipki (0 = isti ton). */
    private fun twoTones(distance: Int): Question {
        val first = (maxOf(0, -distance)..minOf(7, 7 - distance)).random(random)
        val second = first + distance
        val answer = when {
            distance > 0 -> "viši"
            distance < 0 -> "niži"
            else -> "isti"
        }
        val key = when {
            distance == 0 -> SAME
            kotlin.math.abs(distance) == 1 -> STEP
            else -> LEAP
        }
        return Question(
            factKey = key,
            text = "Je li drugi ton viši, niži ili isti?",
            answer = answer,
            options = listOf("niži", "isti", "viši"),
            hint = "Zamisli da pjevaš oba tona: ide li glas gore (viši) ili dolje (niži)? Sviraj ponovo 🔊 koliko god treba.",
            solution = "Drugi ton je $answer: ${Notes.octaveName(first)} → ${Notes.octaveName(second)}.",
            mode = AnswerMode.CHOICES,
            listen = listOf(Notes.midi(first), Notes.midi(second)),
        )
    }

    /** Tri tona: smjer melodije. */
    private fun melody(): Question {
        val shape = MelodyShape.entries.random(random)
        val steps: List<Int> = when (shape) {
            MelodyShape.UP -> { val a = (0..3).random(random); listOf(a, a + (1..2).random(random), a + (3..4).random(random)) }
            MelodyShape.DOWN -> { val a = (4..7).random(random); listOf(a, a - (1..2).random(random), a - (3..4).random(random)) }
            MelodyShape.UP_DOWN -> { val top = (3..7).random(random); listOf(top - (2..3).random(random), top, top - (1..3).random(random)) }
            MelodyShape.DOWN_UP -> { val low = (0..4).random(random); listOf(low + (2..3).random(random), low, low + (1..3).random(random)) }
        }
        return Question(
            factKey = MELODY,
            text = "Kuda ide melodija?",
            answer = shape.title,
            options = MelodyShape.entries.map { it.title },
            hint = "Prati glasom: je li svaki sljedeći ton više ili niže od prethodnog?",
            solution = "Melodija ide ${shape.title}: ${steps.joinToString(" → ") { Notes.octaveName(it) }}.",
            mode = AnswerMode.CHOICES,
            listen = steps.map { Notes.midi(it) },
        )
    }

    enum class MelodyShape(val title: String) {
        UP("gore"),
        DOWN("dolje"),
        UP_DOWN("gore pa dolje"),
        DOWN_UP("dolje pa gore"),
    }

    companion object {
        const val STEP = "ear:step"
        const val LEAP = "ear:leap"
        const val SAME = "ear:same"
        const val MELODY = "ear:melody"
    }
}
