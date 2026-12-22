package ba.golkviz.game.music

import ba.golkviz.game.AnswerMode
import ba.golkviz.game.Question

/** Kako se zovu note: slovima (C D E F G A H) ili solmizacijom (do re mi fa sol la si). Bira roditelj. */
enum class NoteNaming { LETTERS, SOLFEGE }

/**
 * Bijele note od c1 (srednje C, step 0) do c2 (step 7), kako se uče u 1. razredu muzičke škole.
 * MIDI broj: c1 = 60.
 */
object Notes {
    const val LOWEST_STEP = 0  // c1
    const val HIGHEST_STEP = 7 // c2
    const val C1_MIDI = 60

    private val LETTERS = listOf("C", "D", "E", "F", "G", "A", "H")
    private val SOLFEGE = listOf("do", "re", "mi", "fa", "sol", "la", "si")
    private val SEMITONES = listOf(0, 2, 4, 5, 7, 9, 11)

    /** "G" ili "sol" – naziv bez oktave. */
    fun name(step: Int, naming: NoteNaming): String =
        if (naming == NoteNaming.LETTERS) LETTERS[step % 7] else SOLFEGE[step % 7]

    /** "g1", "c2" – naziv s oktavom, kako se piše u muzičkoj školi. */
    fun octaveName(step: Int): String = LETTERS[step % 7].lowercase() + (1 + step / 7)

    fun midi(step: Int): Int = C1_MIDI + SEMITONES[step % 7] + 12 * (step / 7)

    /** Bijela tipka? (crne su C#, D#, F#, G#, A#) */
    fun isWhite(midi: Int): Boolean = (midi % 12) in SEMITONES

    /** Gdje je nota na linijskom sistemu violinskog ključa (za pomoć). */
    fun position(step: Int): String = when (step) {
        0 -> "ispod linija, na maloj pomoćnoj liniji"
        1 -> "odmah ispod 1. linije"
        2 -> "na 1. liniji (odozdo)"
        3 -> "u 1. praznini"
        4 -> "na 2. liniji"
        5 -> "u 2. praznini"
        6 -> "na 3. liniji (srednjoj)"
        7 -> "u 3. praznini"
        else -> error("Van raspona c1–c2: $step")
    }

    /** Pomoć za pamćenje: koje su note na linijama, a koje u prazninama. */
    fun staffMnemonic(naming: NoteNaming): String =
        if (naming == NoteNaming.LETTERS) {
            "Linije odozdo: E · G · H · D · F, praznine: F · A · C · E"
        } else {
            "Linije odozdo: mi · sol · si · re · fa, praznine: fa · la · do · mi"
        }
}

/** MIDI broj note koju pitanje "pokazuje" (za zvuk nakon odgovora), ili null ako nije muzičko pitanje. */
fun Question.noteMidi(): Int? =
    staffNote?.let { Notes.midi(it.step) }
        ?: answer.toIntOrNull()?.takeIf { mode == AnswerMode.KEYBOARD }
