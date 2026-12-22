package ba.golkviz.game.music

import ba.golkviz.game.AnswerMode
import ba.golkviz.game.FactStats
import ba.golkviz.game.Question
import ba.golkviz.game.QuestionGenerator
import ba.golkviz.game.Repetition
import ba.golkviz.game.weightedPick
import kotlin.random.Random

/** Tabela trajanja za pomoć – ista za note i pauze. */
private const val DURATION_TABLE =
    "Cijela nota = 4 dobe · polovinka = 2 · s tačkom = 3 · četvrtinka = 1 · osminka = ½. Pauze traju isto kao note."

/**
 * Trajanje nota i pauza: nacrtan jedan znak → "Kako se zove?" ili "Koliko dobi traje?".
 * Statistika je po znaku ("dur:QUARTER").
 */
class DurationGenerator(
    private val stats: Map<String, FactStats> = emptyMap(),
    private val repetition: Repetition = Repetition.NORMAL,
    private val random: Random = Random.Default,
) : QuestionGenerator {

    private val symbols = RhythmSymbol.entries.filter { it != RhythmSymbol.EIGHTH_PAIR }

    override fun next(avoid: Set<String>): Question {
        val allowed = symbols.filter { key(it) !in avoid }.ifEmpty { symbols }
        val symbol = random.weightedPick(allowed) { stats[key(it)]?.weight(repetition.boost) ?: 1.0 }
        val rhythm = Rhythm(listOf(symbol))
        val solution = "Ovo je ${symbol.title} (${Beats.text(symbol.beats)})."

        return if (random.nextBoolean()) {
            // Netačni nazivi: iste vrste (nota ↔ nota) i ista dužina druge vrste (četvrtinka ↔ četvrtinska pauza)
            val sameKind = symbols.filter { it.isRest == symbol.isRest && it != symbol }.shuffled(random)
            val twin = symbols.filter { it.isRest != symbol.isRest && it.beats == symbol.beats }
            val wrong = (twin + sameKind).distinct().take(3).map { it.title }
            Question(
                factKey = key(symbol),
                text = "Kako se zove ovaj znak?",
                answer = symbol.title,
                options = (wrong + symbol.title).shuffled(random),
                hint = DURATION_TABLE,
                solution = solution,
                mode = AnswerMode.CHOICES,
                rhythm = rhythm,
            )
        } else {
            val answer = Beats.text(symbol.beats)
            val wrong = listOf(4.0, 3.0, 2.0, 1.0, 0.5).filter { it != symbol.beats }.shuffled(random).take(3)
            Question(
                factKey = key(symbol),
                text = "Koliko dobi traje?",
                answer = answer,
                options = (wrong.map { Beats.text(it) } + answer).shuffled(random),
                hint = DURATION_TABLE,
                solution = solution,
                mode = AnswerMode.CHOICES,
                rhythm = rhythm,
            )
        }
    }

    companion object {
        fun key(s: RhythmSymbol) = "dur:${s.name}"
    }
}

/**
 * Takt: nacrtan cijeli takt → "Koja je mjera?" (2/4, 3/4, 4/4),
 * ili takt s jednim "?" → "Koja nota nedostaje?". Statistika: "takt:3/4", "takt:fill".
 */
class MeasureGenerator(
    private val stats: Map<String, FactStats> = emptyMap(),
    private val repetition: Repetition = Repetition.NORMAL,
    private val random: Random = Random.Default,
) : QuestionGenerator {

    private val keys = listOf(METER_KEYS.getValue(2), METER_KEYS.getValue(3), METER_KEYS.getValue(4), FILL_KEY)

    override fun next(avoid: Set<String>): Question {
        val allowed = keys.filter { it !in avoid }.ifEmpty { keys }
        val key = random.weightedPick(allowed) { stats[it]?.weight(repetition.boost) ?: 1.0 }
        return if (key == FILL_KEY) fillQuestion() else meterQuestion(METER_KEYS.entries.single { it.value == key }.key)
    }

    private fun meterQuestion(beats: Int): Question {
        val measure = measure(beats)
        val answer = "$beats/4"
        return Question(
            factKey = METER_KEYS.getValue(beats),
            text = "Koja je mjera ovog takta?",
            answer = answer,
            options = listOf("2/4", "3/4", "4/4"),
            hint = "Saberi dobe: četvrtinka = 1, polovinka = 2, s tačkom = 3, cijela = 4, dvije osminke = 1, pauze isto.",
            solution = "${Beats.sum(measure)} = $beats dobe → $answer",
            mode = AnswerMode.CHOICES,
            rhythm = Rhythm(measure, beatsPerMeasure = beats, showTimeSignature = false),
        )
    }

    private fun fillQuestion(): Question {
        val beats = listOf(2, 3, 4).random(random)
        // takt bez pauza i osminki na mjestu "?", da je odgovor jedna nota
        var measure: List<RhythmSymbol>
        var missing: Int
        do {
            measure = measure(beats)
            val candidates = measure.indices.filter { measure[it] in FILLABLE }
            missing = if (candidates.isEmpty()) -1 else candidates.random(random)
        } while (missing < 0 || measure.size < 2)

        val answer = measure[missing]
        val have = measure.filterIndexed { i, _ -> i != missing }.sumOf { it.beats }
        val wrong = FILLABLE.filter { it.beats != answer.beats }.shuffled(random).take(3)
        return Question(
            factKey = FILL_KEY,
            text = "Koja nota nedostaje?",
            answer = answer.title,
            options = (wrong.map { it.title } + answer.title).shuffled(random),
            hint = "Mjera je $beats/4 → takt ima $beats dobe. Već ima ${Beats.text(have)}, fali još ${Beats.text(beats - have)}.",
            solution = "Nedostaje ${answer.title}: ${Beats.sum(measure)} = $beats dobe.",
            mode = AnswerMode.CHOICES,
            rhythm = Rhythm(measure, beatsPerMeasure = beats, showTimeSignature = true, missingIndex = missing),
        )
    }

    /** Nasumičan takt koji tačno popuni [beats] dobi (cijele dobe; osminke idu u paru). */
    fun measure(beats: Int): List<RhythmSymbol> {
        val result = mutableListOf<RhythmSymbol>()
        var left = beats
        while (left > 0) {
            val fits = MEASURE_SYMBOLS.filter { it.beats <= left && !(it == RhythmSymbol.WHOLE && beats != 4) }
            val next = fits.random(random)
            result += next
            left -= next.beats.toInt()
        }
        return result
    }

    companion object {
        val METER_KEYS = mapOf(2 to "takt:2/4", 3 to "takt:3/4", 4 to "takt:4/4")
        const val FILL_KEY = "takt:fill"

        private val MEASURE_SYMBOLS = listOf(
            RhythmSymbol.QUARTER, RhythmSymbol.QUARTER, RhythmSymbol.HALF, RhythmSymbol.EIGHTH_PAIR,
            RhythmSymbol.DOTTED_HALF, RhythmSymbol.WHOLE, RhythmSymbol.QUARTER_REST, RhythmSymbol.HALF_REST,
        )
        private val FILLABLE = listOf(RhythmSymbol.WHOLE, RhythmSymbol.DOTTED_HALF, RhythmSymbol.HALF, RhythmSymbol.QUARTER)
    }
}
