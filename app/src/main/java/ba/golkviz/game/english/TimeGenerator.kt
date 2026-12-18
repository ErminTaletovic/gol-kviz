package ba.golkviz.game.english

import ba.golkviz.game.AnswerMode
import ba.golkviz.game.ClockFace
import ba.golkviz.game.FactStats
import ba.golkviz.game.Question
import ba.golkviz.game.QuestionGenerator
import ba.golkviz.game.Repetition
import ba.golkviz.game.weightedPick
import kotlin.random.Random

/** Četiri oblika koja se uče u 4. razredu, s pravilom na bosanskom. */
enum class TimeKind(val minute: Int, val key: String) {
    O_CLOCK(0, "oclock"),
    QUARTER_PAST(15, "quarterpast"),
    HALF_PAST(30, "half"),
    QUARTER_TO(45, "quarterto"),
}

/**
 * Telling the time: na ekranu je sat, pitanje "What time is it?", odgovori npr. "half past three".
 * Statistika je po obliku ("time:half"), jer djeca griješe oblik, a ne broj sati.
 */
class TimeGenerator(
    private val stats: Map<String, FactStats> = emptyMap(),
    private val repetition: Repetition = Repetition.NORMAL,
    private val random: Random = Random.Default,
) : QuestionGenerator {

    override fun next(avoid: Set<String>): Question {
        val kinds = TimeKind.entries.filter { key(it) !in avoid }.ifEmpty { TimeKind.entries }
        val kind = random.weightedPick(kinds) { stats[key(it)]?.weight(repetition.boost) ?: 1.0 }
        val hour = random.nextInt(1, 13)
        val answer = phrase(hour, kind.minute)
        return Question(
            factKey = key(kind),
            text = "What time is it?",
            answer = answer,
            options = (wrongTimes(hour, kind.minute).take(3) + answer).shuffled(random),
            hint = hint(hour, kind),
            solution = "It's $answer.",
            mode = AnswerMode.CHOICES,
            clock = ClockFace(hour, kind.minute),
        )
    }

    /** Tipične greške: sat više/manje, past ↔ to, drugi oblik, zamijenjene kazaljke. */
    private fun wrongTimes(hour: Int, minute: Int): List<String> {
        val answer = phrase(hour, minute)
        val near = listOfNotNull(
            phrase(next(hour), minute),
            phrase(previous(hour), minute),
            swappedHands(hour, minute),
        )
        val otherKinds = TimeKind.entries.filter { it.minute != minute }.map { phrase(hour, it.minute) }
        return (near.shuffled(random) + otherKinds.shuffled(random)).filter { it != answer }.distinct()
    }

    /** Dijete pročita kratku kazaljku kao minute, a dugu kao sate (npr. 3:00 → "quarter past twelve"). */
    private fun swappedHands(hour: Int, minute: Int): String? {
        val readMinute = (hour % 12) * 5
        val readHour = if (minute == 0) 12 else minute / 5
        return if (readMinute in TimeKind.entries.map { it.minute }) phrase(readHour, readMinute) else null
    }

    private fun hint(hour: Int, kind: TimeKind): String {
        val h = WORDS.getValue(hour)
        return when (kind) {
            TimeKind.O_CLOCK -> "Velika kazaljka je na 12 → o'clock. Mala pokazuje sat: $hour."
            TimeKind.QUARTER_PAST -> "Velika kazaljka na 3 → quarter past (četvrt poslije). Mala je tek prošla $hour."
            TimeKind.HALF_PAST -> "Velika kazaljka na 6 → half past $h. Pazi: kod nas je to \"pola ${BOSNIAN.getValue(next(hour))}\"!"
            TimeKind.QUARTER_TO -> "Velika kazaljka na 9 → quarter to (četvrt do). Mala je skoro na ${next(hour)}."
        }
    }

    companion object {
        fun key(kind: TimeKind) = "time:${kind.key}"

        private fun next(hour: Int) = hour % 12 + 1
        private fun previous(hour: Int) = if (hour == 1) 12 else hour - 1

        /** 3:30 → "half past three", 3:45 → "quarter to four". */
        fun phrase(hour: Int, minute: Int): String = when (minute) {
            0 -> "${WORDS.getValue(hour)} o'clock"
            15 -> "quarter past ${WORDS.getValue(hour)}"
            30 -> "half past ${WORDS.getValue(hour)}"
            45 -> "quarter to ${WORDS.getValue(next(hour))}"
            else -> error("Podržani su samo puni sat, četvrt i pola: $minute")
        }

        private val WORDS = mapOf(
            1 to "one", 2 to "two", 3 to "three", 4 to "four", 5 to "five", 6 to "six",
            7 to "seven", 8 to "eight", 9 to "nine", 10 to "ten", 11 to "eleven", 12 to "twelve",
        )

        private val BOSNIAN = mapOf(
            1 to "jedan", 2 to "dva", 3 to "tri", 4 to "četiri", 5 to "pet", 6 to "šest",
            7 to "sedam", 8 to "osam", 9 to "devet", 10 to "deset", 11 to "jedanaest", 12 to "dvanaest",
        )
    }
}
