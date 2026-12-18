package ba.golkviz.game.english

import ba.golkviz.game.AnswerMode
import ba.golkviz.game.ClockFace
import ba.golkviz.game.FactStats
import ba.golkviz.game.Question
import ba.golkviz.game.QuestionGenerator
import ba.golkviz.game.Repetition
import ba.golkviz.game.weightedPick
import kotlin.random.Random

/**
 * Oblici vremena, grupisani za statistiku i pametno ponavljanje.
 * Osnovni (puni sat, četvrt, pola) se uče prvi; "5 minuta" se otključavaju kad su osnovni savladani.
 */
enum class TimeKind(val key: String, val minutes: List<Int>, val basic: Boolean) {
    O_CLOCK("oclock", listOf(0), basic = true),
    QUARTER_PAST("quarterpast", listOf(15), basic = true),
    HALF_PAST("half", listOf(30), basic = true),
    QUARTER_TO("quarterto", listOf(45), basic = true),
    MINUTES_PAST("past", listOf(5, 10, 20, 25), basic = false),
    MINUTES_TO("to", listOf(35, 40, 50, 55), basic = false),
}

/**
 * Telling the time: na ekranu je sat, pitanje "What time is it?", odgovori npr. "half past three".
 * Statistika je po obliku ("time:half"), jer djeca griješe oblik, a ne broj sati.
 *
 * @param advanced uključuje i "ten past", "twenty to"…; zadano: kad su osnovni oblici savladani
 */
class TimeGenerator(
    private val stats: Map<String, FactStats> = emptyMap(),
    private val repetition: Repetition = Repetition.NORMAL,
    private val random: Random = Random.Default,
    private val advanced: Boolean = basicsMastered(stats),
) : QuestionGenerator {

    private val kinds = TimeKind.entries.filter { it.basic || advanced }
    private val allowedMinutes = kinds.flatMap { it.minutes }

    override fun next(avoid: Set<String>): Question {
        val candidates = kinds.filter { key(it) !in avoid }.ifEmpty { kinds }
        val kind = random.weightedPick(candidates) { stats[key(it)]?.weight(repetition.boost) ?: 1.0 }
        val minute = kind.minutes.random(random)
        val hour = random.nextInt(1, 13)
        val answer = phrase(hour, minute)
        return Question(
            factKey = key(kind),
            text = "What time is it?",
            answer = answer,
            options = (wrongTimes(hour, minute).take(3) + answer).shuffled(random),
            hint = hint(hour, minute, kind),
            solution = "It's $answer.",
            mode = AnswerMode.CHOICES,
            clock = ClockFace(hour, minute),
        )
    }

    /** Tipične greške: sat više/manje, past ↔ to, susjedne minute, drugi oblik, zamijenjene kazaljke. */
    private fun wrongTimes(hour: Int, minute: Int): List<String> {
        val answer = phrase(hour, minute)
        val mirrored = when {
            minute in 1..29 -> phrase(previous(hour), 60 - minute)   // ten past three ↔ ten to three
            minute in 31..59 -> phrase(next(hour), 60 - minute)      // ten to four ↔ ten past four
            else -> null
        }
        val neighbours = listOf(minute - 5, minute + 5).filter { it in allowedMinutes }.map { phrase(hour, it) }
        val near = listOfNotNull(
            phrase(next(hour), minute),
            phrase(previous(hour), minute),
            mirrored,
            swappedHands(hour, minute),
        ) + neighbours
        val otherKinds = allowedMinutes.filter { it != minute }.map { phrase(hour, it) }
        return (near.shuffled(random) + otherKinds.shuffled(random)).filter { it != answer }.distinct()
    }

    /** Dijete pročita kratku kazaljku kao minute, a dugu kao sate (npr. 3:00 → "quarter past twelve"). */
    private fun swappedHands(hour: Int, minute: Int): String? {
        val readMinute = (hour % 12) * 5
        val readHour = if (minute == 0) 12 else minute / 5
        return if (readMinute in allowedMinutes) phrase(readHour, readMinute) else null
    }

    private fun hint(hour: Int, minute: Int, kind: TimeKind): String {
        val h = WORDS.getValue(hour)
        return when (kind) {
            TimeKind.O_CLOCK -> "Velika kazaljka je na 12 → o'clock. Mala pokazuje sat: $hour."
            TimeKind.QUARTER_PAST -> "Velika kazaljka na 3 → quarter past (četvrt poslije). Mala je tek prošla $hour."
            TimeKind.HALF_PAST -> "Velika kazaljka na 6 → half past $h. Pazi: kod nas je to \"pola ${BOSNIAN.getValue(next(hour))}\"!"
            TimeKind.QUARTER_TO -> "Velika kazaljka na 9 → quarter to (četvrt do). Mala je skoro na ${next(hour)}."
            TimeKind.MINUTES_PAST ->
                "Velika kazaljka na ${minute / 5} → $minute minuta POSLIJE punog sata → \"… past\". Mala je tek prošla $hour."
            TimeKind.MINUTES_TO ->
                "Velika kazaljka na ${minute / 5} → još ${60 - minute} minuta DO ${next(hour)} → \"… to\"."
        }
    }

    companion object {
        fun key(kind: TimeKind) = "time:${kind.key}"

        private fun next(hour: Int) = hour % 12 + 1
        private fun previous(hour: Int) = if (hour == 1) 12 else hour - 1

        /** Osnovni oblici su savladani: dovoljno odgovora i bar 80 % tačnih. Tada dolaze i "ten past", "twenty to"… */
        fun basicsMastered(stats: Map<String, FactStats>): Boolean {
            val basic = TimeKind.entries.filter { it.basic }.mapNotNull { stats[key(it)] }
            val attempts = basic.sumOf { it.attempts }
            val misses = basic.sumOf { it.misses }
            return attempts >= MASTERY_ATTEMPTS && 1.0 - misses.toDouble() / attempts >= MASTERY_ACCURACY
        }

        const val MASTERY_ATTEMPTS = 16
        const val MASTERY_ACCURACY = 0.8

        /** 3:30 → "half past three", 3:45 → "quarter to four", 3:10 → "ten past three", 3:40 → "twenty to four". */
        fun phrase(hour: Int, minute: Int): String = when (minute) {
            0 -> "${WORDS.getValue(hour)} o'clock"
            15 -> "quarter past ${WORDS.getValue(hour)}"
            30 -> "half past ${WORDS.getValue(hour)}"
            45 -> "quarter to ${WORDS.getValue(next(hour))}"
            in MINUTE_WORDS -> "${MINUTE_WORDS.getValue(minute)} past ${WORDS.getValue(hour)}"
            in MINUTE_WORDS.keys.map { 60 - it } -> "${MINUTE_WORDS.getValue(60 - minute)} to ${WORDS.getValue(next(hour))}"
            else -> error("Podržane su minute djeljive s 5: $minute")
        }

        private val MINUTE_WORDS = mapOf(5 to "five", 10 to "ten", 20 to "twenty", 25 to "twenty-five")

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
