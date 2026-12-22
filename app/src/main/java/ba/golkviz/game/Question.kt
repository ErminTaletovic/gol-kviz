package ba.golkviz.game

import ba.golkviz.game.music.MusicSign
import ba.golkviz.game.music.Rhythm

/**
 * Kako dijete odgovara: bira jedan od ponuđenih, sama upisuje broj,
 * slaže riječi pravim redom (tada su [Question.options] riječi, a odgovor rečenica bez tačke),
 * ili tapne tipku na klavijaturi (tada je odgovor MIDI broj tipke, npr. "62" za d1).
 */
enum class AnswerMode { CHOICES, TYPING, ORDER, KEYBOARD }

/** Nota koja se crta na linijskom sistemu (violinski ključ). [step] 0 = c1, 1 = d1 … 7 = c2. */
data class StaffNote(val step: Int)

/** Sat koji se crta uz pitanje (engleski: telling the time). [hour] 1–12, [minute] 0–59. */
data class ClockFace(val hour: Int, val minute: Int) {
    /** Ugao male kazaljke u stepenima od 12 h, u smjeru kazaljke na satu (između dva broja kad nije puni sat). */
    val hourAngle: Float get() = ((hour % 12) + minute / 60f) * 30f

    /** Ugao velike kazaljke u stepenima od 12 h. */
    val minuteAngle: Float get() = minute * 6f
}

/**
 * Jedno pitanje, nezavisno od predmeta (matematika, engleski, muzika).
 * Odgovori su tekst, da isti model radi za brojeve, riječi ("is", "are"...) i tipke ("62").
 */
data class Question(
    val factKey: String,       // npr. "7x8" – ista "činjenica" za 7 × 8 i 8 × 7 (za statistiku)
    val text: String,          // "7 × 8 = ?"
    val answer: String,        // "56"
    val options: List<String>, // 4 ponuđena odgovora, uključujući tačan
    val hint: String,          // "7 × 5 + 7 × 3 = 35 + 21"
    val solution: String,      // "7 × 8 = 56" – prikazuje se nakon odgovora
    val mode: AnswerMode,
    val clock: ClockFace? = null,      // ako postoji, umjesto golmana se crta sat
    val staffNote: StaffNote? = null,  // ako postoji, umjesto golmana se crta nota na linijama
    val rhythm: Rhythm? = null,        // ako postoji, crta se znak trajanja ili cijeli takt
    val sign: MusicSign? = null,       // ako postoji, crta se muzički znak
    val listen: List<Int>? = null,     // sluh: MIDI tonovi koji se sviraju (nema slike, samo zvuk)
) {
    fun isCorrect(input: String): Boolean = input.trim().equals(answer, ignoreCase = true)
}
