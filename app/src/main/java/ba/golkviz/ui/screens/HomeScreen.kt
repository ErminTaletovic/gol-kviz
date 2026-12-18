package ba.golkviz.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ba.golkviz.ui.theme.Chalk
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ba.golkviz.ui.components.BigButton
import ba.golkviz.ui.components.GoalScene
import ba.golkviz.ui.components.LastMatchCard
import ba.golkviz.ui.components.SceneMode
import ba.golkviz.ui.components.ScreenColumn
import ba.golkviz.ui.formatTables
import ba.golkviz.ui.theme.BihYellow
import ba.golkviz.ui.theme.GolKvizTheme
import ba.golkviz.ui.theme.Muted
import ba.golkviz.ui.theme.PitchDark

@Composable
fun HomeScreen(
    goalsToday: Int,
    tables: Set<Int>,
    soundOn: Boolean,
    onPlay: () -> Unit,
    onDivision: () -> Unit,
    onToggleSound: () -> Unit,
    onParent: () -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        ScreenColumn {
            GoalScene(SceneMode.IDLE, Modifier.weight(1f, fill = false))
            LastMatchCard()
            Text("GOL!", style = MaterialTheme.typography.displayMedium, color = BihYellow)
            Text("Golova danas: $goalsToday", style = MaterialTheme.typography.titleLarge)
            Text("Tablice: ${formatTables(tables)}", style = MaterialTheme.typography.bodyLarge, color = Muted)

            Spacer(Modifier.height(4.dp))
            BigButton("IGRAJ", onClick = onPlay)

            // Dijeljenje i (uskoro) engleski, jedno do drugog da stane i na manji telefon
            Row(
                Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                BigButton(
                    "Dijeljenje",
                    onClick = onDivision,
                    modifier = Modifier.weight(1f),
                    color = Chalk,
                    textStyle = MaterialTheme.typography.titleLarge,
                )
                Text(
                    "🇬🇧 Engleski\nuskoro",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(PitchDark, RoundedCornerShape(20.dp))
                        .wrapContentHeight(Alignment.CenterVertically)
                        .padding(8.dp),
                )
            }
        }

        // Roditelji: gornji lijevi ugao (dalje je zaštićeno PIN-om).
        TextButton(
            onClick = onParent,
            modifier = Modifier
                .align(Alignment.TopStart)
                .systemBarsPadding()
                .padding(4.dp),
        ) {
            Text("👤 Roditelji", color = Muted)
        }

        // Zvuk: mala ikonica u gornjem desnom uglu, da ne zauzima mjesto na ekranu.
        val soundLabel = if (soundOn) "Zvuk uključen" else "Zvuk isključen"
        TextButton(
            onClick = onToggleSound,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .systemBarsPadding()
                .padding(4.dp)
                .semantics { contentDescription = soundLabel },
        ) {
            Text(if (soundOn) "🔊" else "🔇", fontSize = 26.sp)
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun HomePreview() = GolKvizTheme { HomeScreen(3, setOf(2, 5, 10), soundOn = true, onPlay = {}, onDivision = {}, onToggleSound = {}, onParent = {}) }
