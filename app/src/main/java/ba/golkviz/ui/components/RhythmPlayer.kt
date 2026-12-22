package ba.golkviz.ui.components

import ba.golkviz.game.music.Rhythm
import ba.golkviz.game.music.RhythmSymbol
import kotlinx.coroutines.delay

/** Jedna doba traje 0,6 s (tempo 100 udaraca u minuti). */
private const val BEAT_MS = 600L
private const val SOUND_MIDI = 67 // g1, ista nota kao na slici

/** Odsvira ritam takta: note kao ton klavira, pauze i "?" kao tišinu odgovarajuće dužine. */
suspend fun playRhythm(rhythm: Rhythm, onNote: (Int) -> Unit) {
    rhythm.symbols.forEachIndexed { i, symbol ->
        val silent = symbol.isRest || i == rhythm.missingIndex
        if (symbol == RhythmSymbol.EIGHTH_PAIR && !silent) {
            onNote(SOUND_MIDI); delay(BEAT_MS / 2)
            onNote(SOUND_MIDI); delay(BEAT_MS / 2)
        } else {
            if (!silent) onNote(SOUND_MIDI)
            delay((symbol.beats * BEAT_MS).toLong())
        }
    }
}
