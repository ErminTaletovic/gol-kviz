package ba.golkviz.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ba.golkviz.ui.theme.BihBlue
import ba.golkviz.ui.theme.Chalk
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val TONE_GAP_MS = 750L

/** Odsvira tonove redom, s razmakom da se jasno čuje svaki. */
suspend fun playTones(midis: List<Int>, onNote: (Int) -> Unit) {
    midis.forEachIndexed { i, midi ->
        if (i > 0) delay(TONE_GAP_MS)
        onNote(midi)
    }
}

/**
 * Sluh: nema slike, samo zvuk. Tonovi se sviraju sami kad se pitanje pojavi,
 * a dugme ih ponavlja koliko god treba. [autoPlay] = false na ekranu promašaja (tamo svira aplikacija).
 */
@Composable
fun ListenCard(midis: List<Int>, onNote: (Int) -> Unit, modifier: Modifier = Modifier, autoPlay: Boolean = true) {
    val scope = rememberCoroutineScope()
    if (autoPlay) {
        LaunchedEffect(midis) {
            delay(400)
            playTones(midis, onNote)
        }
    }
    Column(
        modifier
            .fillMaxWidth()
            .background(Chalk, RoundedCornerShape(16.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("🎧", fontSize = 56.sp)
        Text("Slušaj pažljivo – ${midis.size} tona", color = BihBlue, style = MaterialTheme.typography.titleLarge)
        BigButton(
            "🔊 Ponovo",
            onClick = { scope.launch { playTones(midis, onNote) } },
            color = BihBlue,
            textColor = Chalk,
            textStyle = MaterialTheme.typography.titleLarge,
            height = 52.dp,
        )
    }
}
