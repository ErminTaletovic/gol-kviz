package ba.golkviz.game.zmajevi

import ba.golkviz.game.AnswerMode
import ba.golkviz.game.FactStats
import ba.golkviz.game.Question
import ba.golkviz.game.QuestionGenerator
import ba.golkviz.game.Repetition
import ba.golkviz.game.weightedPick
import kotlin.random.Random

/** Teme kviza o reprezentaciji BiH. */
enum class ZmajeviTopic(val title: String, val hint: String) {
    PLAYERS("Igrači", "Sjeti se ko je zabijao u baražu i na Svjetskom prvenstvu."),
    STAFF("Selektor i štab", "Selektor bira igrače i vodi reprezentaciju."),
    MATCHES("Utakmice", "Baraž: Wales i Italija · SP 2026: Kanada, Švicarska, Katar."),
    HISTORY("Stadioni i historija", "Zmajevi su prvi put igrali na SP-u u Brazilu."),
}

/**
 * Jedno pitanje iz banke. [wrong] su netačni ponuđeni odgovori (bar 3), [explain] se
 * prikazuje nakon gola ili odbrane, [hint] ako nije zadan uzima se savjet teme.
 */
data class TriviaFact(
    val id: String,
    val topic: ZmajeviTopic,
    val question: String,
    val answer: String,
    val wrong: List<String>,
    val explain: String,
    val hint: String? = null,
)

/**
 * Kviz "Zmajevi": pitanja o reprezentaciji BiH iz stalne banke ([ZmajeviBank]).
 * [topic] = null znači sve teme izmiješane. Statistika po pitanju ("bih:dzeko_caps").
 */
class ZmajeviGenerator(
    private val topic: ZmajeviTopic?,
    private val stats: Map<String, FactStats> = emptyMap(),
    private val repetition: Repetition = Repetition.NORMAL,
    private val random: Random = Random.Default,
) : QuestionGenerator {

    private val facts = ZmajeviBank.ALL.filter { topic == null || it.topic == topic }

    override fun next(avoid: Set<String>): Question {
        val allowed = facts.filter { key(it) !in avoid }.ifEmpty { facts }
        val fact = random.weightedPick(allowed) { stats[key(it)]?.weight(repetition.boost) ?: 1.0 }
        return Question(
            factKey = key(fact),
            text = fact.question,
            answer = fact.answer,
            options = (fact.wrong.shuffled(random).take(3) + fact.answer).shuffled(random),
            hint = fact.hint ?: fact.topic.hint,
            solution = fact.explain,
            mode = AnswerMode.CHOICES,
        )
    }

    companion object {
        const val PREFIX = "bih:"
        fun key(f: TriviaFact) = PREFIX + f.id
    }
}
