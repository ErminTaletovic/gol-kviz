package ba.golkviz.game

/** Kako dijete odgovara: bira jedan od ponuđenih ili sama upisuje odgovor. */
enum class AnswerMode { CHOICES, TYPING }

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
) {
    fun isCorrect(input: String): Boolean = input.trim().equals(answer, ignoreCase = true)
}
