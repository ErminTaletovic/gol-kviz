package ba.golkviz.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import ba.golkviz.data.Player
import ba.golkviz.game.FactStats
import ba.golkviz.game.music.Melodies
import ba.golkviz.game.music.Melody
import ba.golkviz.game.music.NoteNaming
import ba.golkviz.game.music.Notes
import ba.golkviz.ui.GameState
import ba.golkviz.ui.components.BigButton
import ba.golkviz.ui.components.Confetti
import ba.golkviz.ui.components.MelodyStaff
import ba.golkviz.ui.components.PianoKeyboard
import ba.golkviz.ui.components.PopIn
import ba.golkviz.ui.components.ScreenColumn
import ba.golkviz.ui.components.Trophy
import ba.golkviz.ui.theme.BihBlue
import ba.golkviz.ui.theme.BihYellow
import ba.golkviz.ui.theme.Chalk
import ba.golkviz.ui.theme.Muted
import ba.golkviz.ui.theme.PitchDark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Tempo za slušanje i "sviraj sa mnom": 80 udaraca u minuti (jedna doba = 0,75 s). */
private const val BEAT_MS = 750L

/** Manji, podebljan tekst za dva dugmeta u jednom redu. */
private val ButtonText = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold)

/** Izbor pjesme, s brojem sviranja bez greške. */
@Composable
fun SongListScreen(stats: Map<String, FactStats>, midiName: String?, onPick: (Int) -> Unit, onBack: () -> Unit) {
    ScreenColumn(scrollable = true) {
        Text("🎹 Sviraj uz klavijaturu", style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
        MidiStatus(midiName)
        Melodies.ALL.forEachIndexed { i, melody ->
            val played = stats["play:${melody.id}"]
            val clean = played?.let { it.attempts - it.misses } ?: 0
            Column(
                Modifier.fillMaxWidth().background(PitchDark, RoundedCornerShape(16.dp)).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(melody.title, style = MaterialTheme.typography.titleLarge, color = BihYellow)
                Text(
                    "${melody.notes.size} nota" + if (clean > 0) " · bez greške: $clean× ⭐" else "",
                    color = Muted,
                )
                BigButton("SVIRAJ", onClick = { onPick(i) }, textStyle = MaterialTheme.typography.titleLarge, height = 52.dp)
            }
        }
        TextButton(onClick = onBack) { Text("← Nazad", color = Muted) }
    }
}

@Composable
private fun MidiStatus(midiName: String?) {
    Text(
        if (midiName != null) "🎹 Povezano: $midiName – sviraj na svojoj klavijaturi!"
        else "Tapni tipke na ekranu, ili \"Sviraj sa mnom\" na svojoj klavijaturi.",
        color = if (midiName != null) BihYellow else Muted,
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center,
    )
}

/**
 * Sviranje pjesme: note na linijama, tekuća tipka svijetli. Tačna nota (s ekrana ili s prave
 * klavijature) pomjera dalje. "Sviraj sa mnom" pomjera oznaku u tempu, za sviranje bez kabla.
 */
@Composable
fun PlayScreen(
    state: GameState.Playing,
    naming: NoteNaming,
    midiName: String?,
    onKey: (Int) -> Unit,
    onNote: (Int) -> Unit,
    onFinishSelf: (Boolean) -> Unit,
    onBack: () -> Unit,
) {
    val melody = Melodies.ALL[state.melody]
    val scope = rememberCoroutineScope()
    var autoIndex by remember(state.melody) { mutableStateOf<Int?>(null) }
    var askHowItWent by remember(state.melody) { mutableStateOf(false) }
    val shown = autoIndex ?: state.position
    val current = melody.notes.getOrNull(shown)

    // "Ups!" kratko nakon greške
    val oops = remember { Animatable(0f) }
    LaunchedEffect(state.wrongTick) {
        if (state.wrongTick > 0) { oops.snapTo(1f); delay(900); oops.snapTo(0f) }
    }

    ScreenColumn {
        Text(melody.title, style = MaterialTheme.typography.titleLarge, color = BihYellow, textAlign = TextAlign.Center)
        MelodyStaff(melody.notes, shown, Modifier.fillMaxWidth())
        Text(
            current?.let { "Sljedeća: ${noteName(it.midi, naming)}  ·  ${shown + 1}/${melody.notes.size}" } ?: "",
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            if (oops.value > 0f) "Ups! Probaj ponovo 🙂" else "Greške: ${state.mistakes}",
            color = if (oops.value > 0f) BihYellow else Muted,
        )
        PianoKeyboard(
            onKey = { midi ->
                onNote(midi)
                if (autoIndex == null) onKey(midi)
            },
            highlight = current?.midi,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BigButton(
                "🔊 Slušaj",
                onClick = { scope.launch { playMelody(melody, onNote) } },
                modifier = Modifier.weight(1f),
                color = Chalk,
                textStyle = ButtonText,
                height = 52.dp,
            )
            BigButton(
                "🎵 Sviraj sa mnom",
                onClick = {
                    scope.launch {
                        melody.notes.forEachIndexed { i, note ->
                            autoIndex = i
                            delay((note.beats * BEAT_MS).toLong())
                        }
                        askHowItWent = true
                    }
                },
                modifier = Modifier.weight(1.6f),
                color = BihBlue,
                textColor = Chalk,
                textStyle = ButtonText,
                height = 52.dp,
                enabled = autoIndex == null,
            )
        }
        MidiStatus(midiName)
        TextButton(onClick = onBack) { Text("← Pjesme", color = Muted) }
    }

    if (askHowItWent) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Kako je išlo? 🎹") },
            text = { Text("Je li cijela pjesma išla bez greške?") },
            confirmButton = { TextButton(onClick = { askHowItWent = false; onFinishSelf(true) }) { Text("✔ Bez greške") } },
            dismissButton = { TextButton(onClick = { askHowItWent = false; onFinishSelf(false) }) { Text("Bilo je grešaka") } },
        )
    }
}

/** Odsvira melodiju tonom klavira, u tempu 80. */
suspend fun playMelody(melody: Melody, onNote: (Int) -> Unit) {
    melody.notes.forEach { note ->
        onNote(note.midi)
        delay((note.beats * BEAT_MS).toLong())
    }
}

private fun noteName(midi: Int, naming: NoteNaming): String {
    val step = Melodies.stepOf(midi)
    return if (naming == NoteNaming.LETTERS) Notes.octaveName(step) else "${Notes.name(step, naming)} (${Notes.octaveName(step)})"
}

/** Kraj pjesme: bez greške je GOL i pehar, inače pohvala i "probaj ponovo". */
@Composable
fun SongDoneScreen(state: GameState.SongDone, player: Player, onAgain: () -> Unit, onSongs: () -> Unit) {
    val melody = Melodies.ALL[state.melody]
    Box(Modifier.fillMaxSize()) {
        ScreenColumn {
            if (state.clean) PopIn { Trophy(Modifier.height(140.dp)) }
            Text(
                if (state.clean) "GOL! Bez greške! ⚽" else "${player.say("Odsvirala", "Odsvirao")} si do kraja!",
                style = MaterialTheme.typography.headlineMedium,
                color = BihYellow,
                textAlign = TextAlign.Center,
            )
            Text(melody.title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            state.mistakes?.takeIf { it > 0 }?.let {
                Text("Grešaka: $it – vježbom do savršenstva 💪", color = Muted, textAlign = TextAlign.Center)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BigButton("PONOVO", onClick = onAgain, modifier = Modifier.weight(1f), color = Chalk, textStyle = MaterialTheme.typography.titleLarge)
                BigButton("PJESME", onClick = onSongs, modifier = Modifier.weight(1f), textStyle = MaterialTheme.typography.titleLarge)
            }
        }
        if (state.clean) Confetti(Modifier.fillMaxSize())
    }
}
