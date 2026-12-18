package ba.golkviz.game.english

import ba.golkviz.game.AnswerMode
import ba.golkviz.game.FactStats
import ba.golkviz.game.Question
import ba.golkviz.game.QuestionGenerator
import ba.golkviz.game.Repetition
import ba.golkviz.game.weightedPick
import kotlin.random.Random

/** Ko je subjekt rečenice, šta mu ide (am/is/are) i kako se kaže na bosanskom. */
data class Person(val english: String, val bosnian: String, val be: String)

/**
 * "to be": She ___ at school. → am / is / are
 * Rečenice se slažu iz liste subjekata i dopuna. Statistika je po subjektu ("be:she").
 */
class ToBeGenerator(
    private val stats: Map<String, FactStats> = emptyMap(),
    private val repetition: Repetition = Repetition.NORMAL,
    private val random: Random = Random.Default,
) : QuestionGenerator {

    override fun next(avoid: Set<String>): Question {
        val allowed = SUBJECTS.filter { key(it) !in avoid }.ifEmpty { SUBJECTS }
        val subject = random.weightedPick(allowed) { stats[key(it)]?.weight(repetition.boost) ?: 1.0 }
        val rest = COMPLEMENTS.random(random)
        return Question(
            factKey = key(subject),
            text = "${subject.english} ___ $rest.",
            answer = subject.be,
            options = FORMS.shuffled(random),
            hint = hint(subject),
            solution = "${subject.english} ${subject.be} $rest.",
            mode = AnswerMode.CHOICES,
        )
    }

    private fun hint(s: Person): String = when {
        s.english == "I" -> "I = ja → uz I uvijek ide am."
        s.english == "You" -> "you = ti / vi → uz you uvijek ide are (i kad je jedna osoba)."
        s.be == "is" -> "${s.english} = ${s.bosnian} → jedna osoba ili stvar → is"
        else -> "${s.english} = ${s.bosnian} → više njih → are"
    }

    companion object {
        val FORMS = listOf("am", "is", "are")

        fun key(s: Person) = "be:${s.english.lowercase()}"

        val SUBJECTS = listOf(
            Person("I", "ja", "am"),
            Person("You", "ti / vi", "are"),
            Person("He", "on", "is"),
            Person("She", "ona", "is"),
            Person("It", "ono", "is"),
            Person("We", "mi", "are"),
            Person("They", "oni", "are"),
            Person("My dad", "moj tata", "is"),
            Person("My friends", "moji prijatelji", "are"),
            Person("Our team", "naš tim", "is"),
            Person("The fans", "navijači", "are"),
            Person("The dog", "pas", "is"),
            Person("My sister and I", "moja sestra i ja", "are"),
        )

        val COMPLEMENTS = listOf(
            "at school", "at home", "happy", "in the park", "from Bosnia",
            "hungry", "ready", "at the stadium", "tired",
        )
    }
}
