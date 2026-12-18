package ba.golkviz.game.english

import ba.golkviz.game.AnswerMode
import ba.golkviz.game.FactStats
import ba.golkviz.game.Question
import ba.golkviz.game.QuestionGenerator
import ba.golkviz.game.Repetition
import ba.golkviz.game.weightedPick
import kotlin.random.Random

/** Rečenica s interpunkcijom na kraju i prevodom na bosanski. */
data class Sentence(val english: String, val bosnian: String) {
    /** Riječi bez završnog znaka: "I am ten years old." → [I, am, ten, years, old] */
    val words: List<String> get() = english.trimEnd('.', '?', '!').split(" ")
}

/**
 * Kratke rečenice: riječi su izmiješane, dijete ih tapa pravim redom.
 * Pomoć je prevod na bosanski. Statistika je po rečenici ("sent:i am ten years old").
 */
class SentenceGenerator(
    private val stats: Map<String, FactStats> = emptyMap(),
    private val repetition: Repetition = Repetition.NORMAL,
    private val random: Random = Random.Default,
) : QuestionGenerator {

    override fun next(avoid: Set<String>): Question {
        val allowed = SENTENCES.filter { key(it) !in avoid }.ifEmpty { SENTENCES }
        val sentence = random.weightedPick(allowed) { stats[key(it)]?.weight(repetition.boost) ?: 1.0 }
        val words = sentence.words
        return Question(
            factKey = key(sentence),
            text = "Složi rečenicu!",
            answer = words.joinToString(" "),
            options = shuffledDifferently(words),
            hint = "Na bosanskom: ${sentence.bosnian}",
            solution = sentence.english,
            mode = AnswerMode.ORDER,
        )
    }

    /** Izmiješa riječi tako da nikad ne ostanu u tačnom redu. */
    private fun shuffledDifferently(words: List<String>): List<String> {
        if (words.toSet().size < 2) return words
        var shuffled = words.shuffled(random)
        while (shuffled == words) shuffled = words.shuffled(random)
        return shuffled
    }

    companion object {
        fun key(s: Sentence) = "sent:" + s.words.joinToString(" ").lowercase()

        val SENTENCES = listOf(
            Sentence("I am ten years old.", "Imam deset godina."),
            Sentence("My name is Sara.", "Zovem se Sara."),
            Sentence("She is my best friend.", "Ona je moja najbolja prijateljica."),
            Sentence("We are in the park.", "Mi smo u parku."),
            Sentence("They are happy today.", "Danas su sretni."),
            Sentence("My mum is a teacher.", "Moja mama je učiteljica."),
            Sentence("The cat is under the table.", "Mačka je ispod stola."),
            Sentence("It is a sunny day.", "Sunčan je dan."),
            Sentence("I have got a dog.", "Imam psa."),
            Sentence("He has got a red ball.", "On ima crvenu loptu."),
            Sentence("I like football.", "Volim fudbal."),
            Sentence("My brother likes pizza.", "Moj brat voli picu."),
            Sentence("I don't like rain.", "Ne volim kišu."),
            Sentence("I can swim.", "Znam plivati."),
            Sentence("She can play the piano.", "Ona zna svirati klavir."),
            Sentence("I go to school every day.", "Idem u školu svaki dan."),
            Sentence("We play football after school.", "Igramo fudbal poslije škole."),
            Sentence("Bosnia and Herzegovina is my country.", "Bosna i Hercegovina je moja država."),
            Sentence("Our team scores a goal.", "Naš tim daje gol."),
            Sentence("The goalkeeper is very tall.", "Golman je jako visok."),
            Sentence("Where is my bag?", "Gdje je moja torba?"),
            Sentence("Do you like apples?", "Voliš li jabuke?"),
            Sentence("How old are you?", "Koliko imaš godina?"),
            Sentence("Can you help me?", "Možeš li mi pomoći?"),
        )
    }
}
