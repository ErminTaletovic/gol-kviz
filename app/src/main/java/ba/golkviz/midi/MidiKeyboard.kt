package ba.golkviz.midi

import android.content.Context
import android.content.pm.PackageManager
import android.media.midi.MidiDevice
import android.media.midi.MidiDeviceInfo
import android.media.midi.MidiManager
import android.media.midi.MidiOutputPort
import android.media.midi.MidiReceiver
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import ba.golkviz.game.music.MidiNoteParser

/**
 * Prava klavijatura preko MIDI-ja (npr. Farfisa → USB-MIDI kabl → OTG → telefon).
 * Sama se spoji čim se uređaj uključi i javlja svaku pritisnutu tipku u [onNote] (na glavnom threadu).
 * Ne treba internet ni posebne dozvole; na telefonu bez MIDI podrške jednostavno ne radi ništa.
 */
class MidiKeyboard(context: Context) {

    /** Kome se šalju pritisnute tipke (postavlja ekran za sviranje). */
    var onNote: (Int) -> Unit = {}

    /** Ime povezanog uređaja (npr. "UM-ONE"), ili null ako ništa nije povezano. */
    var connectedName: String? by mutableStateOf(null)
        private set

    private val manager: MidiManager? =
        if (context.packageManager.hasSystemFeature(PackageManager.FEATURE_MIDI)) {
            context.getSystemService(Context.MIDI_SERVICE) as? MidiManager
        } else {
            null
        }
    private val main = Handler(Looper.getMainLooper())
    private val open = mutableMapOf<Int, Pair<MidiDevice, MidiOutputPort>>()

    private val callback = object : MidiManager.DeviceCallback() {
        override fun onDeviceAdded(info: MidiDeviceInfo) = connect(info)
        override fun onDeviceRemoved(info: MidiDeviceInfo) = disconnect(info)
    }

    @Suppress("DEPRECATION") // novije metode postoje tek od Androida 13; ove rade na svim verzijama
    fun start() {
        val m = manager ?: return
        m.registerDeviceCallback(callback, main)
        m.devices.forEach(::connect)
    }

    fun stop() {
        manager?.unregisterDeviceCallback(callback)
        open.keys.toList().forEach(::close)
        connectedName = null
    }

    private fun connect(info: MidiDeviceInfo) {
        // "Output" port uređaja = podaci koji idu IZ klavijature U telefon
        if (info.outputPortCount == 0 || info.id in open) return
        manager?.openDevice(info, { device ->
            val port = device?.openOutputPort(0)
            if (device == null || port == null) {
                device?.close()
                return@openDevice
            }
            val parser = MidiNoteParser()
            port.connect(object : MidiReceiver() {
                override fun onSend(msg: ByteArray, offset: Int, count: Int, timestamp: Long) {
                    val notes = parser.parse(msg, offset, count)
                    if (notes.isNotEmpty()) main.post { notes.forEach { onNote(it) } }
                }
            })
            open[info.id] = device to port
            connectedName = info.properties.getString(MidiDeviceInfo.PROPERTY_NAME) ?: "MIDI klavijatura"
        }, main)
    }

    private fun disconnect(info: MidiDeviceInfo) {
        close(info.id)
        if (open.isEmpty()) connectedName = null
    }

    private fun close(id: Int) {
        open.remove(id)?.let { (device, port) ->
            runCatching { port.close() }
            runCatching { device.close() }
        }
    }
}
