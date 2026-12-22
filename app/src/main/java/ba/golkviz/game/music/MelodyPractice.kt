package ba.golkviz.game.music

/** Šta se desilo kad je dijete pritisnulo tipku. */
enum class PressResult { CORRECT, WRONG, FINISHED }

/**
 * Sviranje melodije notu po notu: čeka tačnu notu, broji greške.
 * Nota se priznaje u bilo kojoj oktavi (Farfisa može biti podešena oktavu više ili niže).
 * Upotreba: [current] → [press] … dok ne vrati FINISHED.
 */
class MelodyPractice(val melody: Melody) {

    var position = 0
        private set

    var mistakes = 0
        private set

    val isFinished: Boolean get() = position >= melody.notes.size

    val current: MelodyNote? get() = melody.notes.getOrNull(position)

    fun press(midi: Int): PressResult {
        val expected = current ?: return PressResult.FINISHED
        return if (Math.floorMod(midi - expected.midi, 12) == 0) {
            position++
            if (isFinished) PressResult.FINISHED else PressResult.CORRECT
        } else {
            mistakes++
            PressResult.WRONG
        }
    }
}
