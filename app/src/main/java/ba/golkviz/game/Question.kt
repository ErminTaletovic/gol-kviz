package ba.golkviz.game

/**
 * Kako dijete odgovara: bira jedan od ponuđenih, sama upisuje broj,
 * ili slaže riječi pravim redom (tada su [Question.options] riječi, a odgovor rečenica bez tačke).
 */
enum class AnswerMode { CHOICES, TYPING, ORDER }

/** Sat koji se crta uz pitanje (engleski: telling the time). [hour] 1–12, [minute] 0–59. */
data class ClockFace(val hour: Int, val minute: Int) {
    /** Ugao male kazaljke u stepenima od 12 h, u smjeru kazaljke na satu (između dva broja kad nije puni sat). */
    val hourAngle: Float get() = ((hour % 12) + minute / 60f) * 30f

    /** Ugao velike kazaljke u stepenima od 12 h. */
    val minuteAngle: Float get() = minute * 6f
}

/**
 * Jedno pitanje, nezavisno od predmeta (množenje sada, kasnije dijeljenje i engleski).
 * Odgovori su tekst, da isti model kasnije radi i za engleski ("is", "are"...).
 */
data class Question(
    val factKey: String,       // npr. "7x8" – ista "činjenica" za 7 × 8 i 8 × 7 (za statistiku)
    val text: String,          // "7 × 8 = ?"
    val answer: String,        // "56"
    val options: List<String>, // 4 ponuđena odgovora, uključujući tačan
    val hint: String,          // "7 × 5 + 7 × 3 = 35 + 21"
    val solution: String,      // "7 × 8 = 56" – prikazuje se nakon odgovora
    val mode: AnswerMode,
    val clock: ClockFace? = null, // ako postoji, umjesto golmana se crta sat
) {
    fun isCorrect(input: String): Boolean = input.trim().equals(answer, ignoreCase = true)
}
