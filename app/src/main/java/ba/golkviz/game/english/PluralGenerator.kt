package ba.golkviz.game.english

import ba.golkviz.game.AnswerMode
import ba.golkviz.game.FactStats
import ba.golkviz.game.Question
import ba.golkviz.game.QuestionGenerator
import ba.golkviz.game.Repetition
import ba.golkviz.game.weightedPick
import kotlin.random.Random

/** Pravila za množinu, s kratkim objašnjenjem na bosanskom. */
enum class PluralRule(val explanation: String) {
    S("Većina riječi dobije samo -s."),
    ES("Riječi koje završavaju na -s, -x, -ch, -sh dobiju -es."),
    IES("Suglasnik + y → y postaje -ies."),
    VOWEL_Y("Samoglasnik + y → samo dodaj -s."),
    VES("Riječi na -f ili -fe → -ves."),
    IRREGULAR("Nepravilna riječ – ovu treba zapamtiti!"),
}

data class Noun(val singular: String, val plural: String, val bosnian: String, val rule: PluralRule)

/**
 * Množina: one box → two ___ → boxes / boxs / box
 * Netačni ponuđeni odgovori nastaju primjenom pogrešnog pravila. Statistika je po riječi ("pl:box").
 */
class PluralGenerator(
    private val stats: Map<String, FactStats> = emptyMap(),
    private val repetition: Repetition = Repetition.NORMAL,
    private val random: Random = Random.Default,
) : QuestionGenerator {

    override fun next(avoid: Set<String>): Question {
        val allowed = NOUNS.filter { key(it) !in avoid }.ifEmpty { NOUNS }
        val noun = random.weightedPick(allowed) { stats[key(it)]?.weight(repetition.boost) ?: 1.0 }
        return Question(
            factKey = key(noun),
            text = "one ${noun.singular} → two ___",
            answer = noun.plural,
            options = (wrongPlurals(noun).take(3) + noun.plural).shuffled(random),
            hint = "${noun.rule.explanation} (${noun.singular} = ${noun.bosnian})",
            solution = "one ${noun.singular} → two ${noun.plural}",
            mode = AnswerMode.CHOICES,
        )
    }

    /** Greške koje djeca prave: pogrešno pravilo ili riječ bez promjene. */
    private fun wrongPlurals(noun: Noun): List<String> {
        val w = noun.singular
        val candidates = listOfNotNull(
            w + "s",
            w + "es",
            if (w.endsWith("y")) w.dropLast(1) + "ies" else null,
            if (w.endsWith("f")) w.dropLast(1) + "ves" else null,
            if (w.endsWith("fe")) w.dropLast(2) + "ves" else null,
            w,
            w + "en",
            w + "ies",
        )
        return candidates.filter { it != noun.plural }.distinct().shuffled(random)
    }

    companion object {
        fun key(n: Noun) = "pl:${n.singular}"

        val NOUNS = listOf(
            Noun("cat", "cats", "mačka", PluralRule.S),
            Noun("dog", "dogs", "pas", PluralRule.S),
            Noun("ball", "balls", "lopta", PluralRule.S),
            Noun("book", "books", "knjiga", PluralRule.S),
            Noun("goal", "goals", "gol", PluralRule.S),
            Noun("apple", "apples", "jabuka", PluralRule.S),
            Noun("bus", "buses", "autobus", PluralRule.ES),
            Noun("box", "boxes", "kutija", PluralRule.ES),
            Noun("watch", "watches", "sat", PluralRule.ES),
            Noun("glass", "glasses", "čaša", PluralRule.ES),
            Noun("match", "matches", "utakmica", PluralRule.ES),
            Noun("fox", "foxes", "lisica", PluralRule.ES),
            Noun("baby", "babies", "beba", PluralRule.IES),
            Noun("city", "cities", "grad", PluralRule.IES),
            Noun("party", "parties", "zabava", PluralRule.IES),
            Noun("story", "stories", "priča", PluralRule.IES),
            Noun("boy", "boys", "dječak", PluralRule.VOWEL_Y),
            Noun("toy", "toys", "igračka", PluralRule.VOWEL_Y),
            Noun("day", "days", "dan", PluralRule.VOWEL_Y),
            Noun("knife", "knives", "nož", PluralRule.VES),
            Noun("leaf", "leaves", "list", PluralRule.VES),
            Noun("wolf", "wolves", "vuk", PluralRule.VES),
            Noun("child", "children", "dijete", PluralRule.IRREGULAR),
            Noun("man", "men", "muškarac", PluralRule.IRREGULAR),
            Noun("woman", "women", "žena", PluralRule.IRREGULAR),
            Noun("foot", "feet", "stopalo", PluralRule.IRREGULAR),
            Noun("tooth", "teeth", "zub", PluralRule.IRREGULAR),
            Noun("mouse", "mice", "miš", PluralRule.IRREGULAR),
            Noun("person", "people", "osoba", PluralRule.IRREGULAR),
            Noun("fish", "fish", "riba", PluralRule.IRREGULAR),
        )
    }
}
