package ba.golkviz.sound

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import ba.golkviz.R

/** Zvukovi igre. Fajlovi su u res/raw, a generiše ih tools/generate_sounds.py. */
enum class Sound(val resId: Int) {
    GOAL(R.raw.goal),
    SAVE(R.raw.save),
    WIN(R.raw.win),
}

/** Kratki zvukovi preko SoundPool-a (brz start, bez kašnjenja). */
class SoundPlayer(context: Context) {

    private val pool = SoundPool.Builder()
        .setMaxStreams(2)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val ids = Sound.entries.associateWith { pool.load(context, it.resId, 1) }

    var enabled = true

    fun play(sound: Sound) {
        if (enabled) pool.play(ids.getValue(sound), 1f, 1f, 1, 0, 1f)
    }

    fun release() = pool.release()
}
