package ba.golkviz.game.music

/**
 * Čita MIDI bajtove s klavijature i izdvaja pritisnute tipke (Note On s jačinom > 0).
 * Podržava "running status" (kad klavijatura ne ponavlja statusni bajt) i preskače
 * sve ostalo (Note Off, pedala, clock, active sensing...). Kanal nije bitan.
 */
class MidiNoteParser {
    private var status = 0
    private val data = IntArray(2)
    private var count = 0

    fun parse(bytes: ByteArray, offset: Int = 0, length: Int = bytes.size): List<Int> {
        val notes = mutableListOf<Int>()
        for (i in offset until offset + length) {
            val b = bytes[i].toInt() and 0xFF
            when {
                b >= 0xF8 -> Unit                       // real-time poruke mogu doći bilo gdje: ignoriši
                b >= 0x80 -> { status = if (b >= 0xF0) 0 else b; count = 0 } // novi status (sistemske poništavaju)
                status == 0 -> Unit                     // podaci bez poznatog statusa
                else -> {
                    data[count++] = b
                    if (count == dataLength(status)) {
                        if (status and 0xF0 == 0x90 && data[1] > 0) notes += data[0]
                        count = 0                       // running status: isti status za sljedeću poruku
                    }
                }
            }
        }
        return notes
    }

    private fun dataLength(status: Int) = when (status and 0xF0) {
        0xC0, 0xD0 -> 1
        else -> 2
    }
}
