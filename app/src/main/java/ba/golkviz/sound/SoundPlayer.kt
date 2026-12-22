package ba.golkviz.sound

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import ba.golkviz.R
import kotlin.math.pow

/** Zvukovi igre. Fajlovi su u res/raw, a generiše ih tools/generate_sounds.py. */
enum class Sound(val resId: Int) {
    GOAL(R.raw.goal),
    SAVE(R.raw.save),
    WIN(R.raw.win),
}

/** Kratki zvukovi preko SoundPool-a (brz start, bez kašnjenja). */
class SoundPlayer(context: Context) {

    private val pool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val ids = Sound.entries.associateWith { pool.load(context, it.resId, 1) }
    private val piano = pool.load(context, R.raw.piano_c4, 1)

    var enabled = true

    fun play(sound: Sound) {
        if (enabled) pool.play(ids.getValue(sound), 1f, 1f, 1, 0, 1f)
    }

    /**
     * Ton klavira za MIDI broj (c1 = 60). Jedan snimak c1 se ubrza ili uspori:
     * SoundPool to radi u rasponu od oktave dolje do oktave gore (c – c2).
     */
    fun playNote(midi: Int, force: Boolean = false) {
        if (!enabled && !force) return // [force]: sluh mora svirati i kad je zvuk isključen
        val rate = 2.0.pow((midi - 60) / 12.0).toFloat().coerceIn(0.5f, 2.0f)
        pool.play(piano, 0.9f, 0.9f, 2, 0, rate)
    }

    fun release() = pool.release()
}
