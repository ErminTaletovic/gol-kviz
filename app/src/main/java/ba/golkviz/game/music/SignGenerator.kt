package ba.golkviz.game.music

import ba.golkviz.game.AnswerMode
import ba.golkviz.game.FactStats
import ba.golkviz.game.Question
import ba.golkviz.game.QuestionGenerator
import ba.golkviz.game.Repetition
import ba.golkviz.game.weightedPick
import kotlin.random.Random

/**
 * Muzički znakovi: nacrtan znak → "Kako se zove?" ili "Šta znači?".
 * Netačni odgovori prvo iz iste grupe (npr. p ↔ f ↔ mf). Statistika po znaku ("sign:SHARP").
 */
class SignGenerator(
    private val stats: Map<String, FactStats> = emptyMap(),
    private val repetition: Repetition = Repetition.NORMAL,
    private val random: Random = Random.Default,
) : QuestionGenerator {

    private val signs = MusicSign.entries

    override fun next(avoid: Set<String>): Question {
        val allowed = signs.filter { key(it) !in avoid }.ifEmpty { signs }
        val sign = random.weightedPick(allowed) { stats[key(it)]?.weight(repetition.boost) ?: 1.0 }
        val others = signs.filter { it.group == sign.group && it != sign }.shuffled(random) +
            signs.filter { it.group != sign.group }.shuffled(random)
        val askName = random.nextBoolean()
        val text: (MusicSign) -> String = if (askName) { s -> s.title } else { s -> s.meaning }

        return Question(
            factKey = key(sign),
            text = if (askName) "Kako se zove ovaj znak?" else "Šta znači ovaj znak?",
            answer = text(sign),
            options = (others.map(text).distinct().take(3) + text(sign)).shuffled(random),
            hint = HINTS.getValue(sign.group),
            solution = "${sign.title.replaceFirstChar { it.uppercase() }}: ${sign.meaning}.",
            mode = AnswerMode.CHOICES,
            sign = sign,
        )
    }

    companion object {
        fun key(s: MusicSign) = "sign:${s.name}"

        private val HINTS = mapOf(
            SignGroup.CLEF to "Ključ stoji na početku linija. Violinski se \"vrti\" oko 2. linije (g1), bas ima dvije tačke oko 4. linije (f).",
            SignGroup.BARLINE to "Jedna tanka crta dijeli takt; tanka + debela je kraj; tačke prije crte znače: ponovi.",
            SignGroup.ACCIDENTAL to "Povisilica liči na ljestve (#) – penje se, povisuje. Snizilica liči na malo b – spušta se, snizuje. Razrješilica vraća notu na staro.",
            SignGroup.DYNAMICS to "p = piano (tiho), f = forte (glasno), mf = srednje. Otvoreni \"<\" sve glasnije, \">\" sve tiše.",
            SignGroup.ARTICULATION to "Tačka iznad/ispod note = kratko. Luk preko nota = povezano. Oko s tačkom iznad note = zadrži duže.",
        )
    }
}
