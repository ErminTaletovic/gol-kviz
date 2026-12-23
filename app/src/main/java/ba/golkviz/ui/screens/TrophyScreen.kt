package ba.golkviz.ui.screens

import androidx.compose.ui.Alignment
import ba.golkviz.ui.components.DragonAvatar
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import ba.golkviz.data.Player
import androidx.compose.ui.Modifier
import ba.golkviz.ui.theme.Chalk
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ba.golkviz.ui.components.BigButton
import ba.golkviz.ui.components.Confetti
import ba.golkviz.ui.components.PopIn
import ba.golkviz.ui.components.Trophy
import ba.golkviz.ui.components.ScreenColumn
import ba.golkviz.ui.formatTables
import ba.golkviz.ui.theme.BihBlue
import ba.golkviz.ui.theme.BihYellow
import ba.golkviz.ui.theme.GolKvizTheme
import ba.golkviz.ui.theme.Muted

/** Kraj runde: pehar i nagrada. Trajanje nagrade bira roditelj; nagradu (zasad) daje roditelj. */
@Composable
fun TrophyScreen(
    newTables: Set<Int>,
    rewardMinutes: Int,
    rewardText: String,
    player: Player,
    childName: String? = null,
    onHome: () -> Unit,
    onShootout: () -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        ScreenColumn {
            PopIn {
                Box {
                    Trophy(Modifier.height(140.dp))
                    DragonAvatar(48.dp, Modifier.align(Alignment.BottomEnd))
                }
            }
            val bravo = if (childName != null) "BRAVO, ${childName.uppercase()}!" else "BRAVO!"
            Text(
                bravo,
                style = if (bravo.length <= 12) MaterialTheme.typography.displayMedium else MaterialTheme.typography.headlineMedium,
                color = BihYellow,
                textAlign = TextAlign.Center,
            )
            Text("5 golova! ${player.say("Pobijedila", "Pobijedio")} si!", style = MaterialTheme.typography.titleLarge)

            if (newTables.isNotEmpty()) {
                Text(
                    "🔓 ${player.say("Otključala", "Otključao")} si nove tablice: ${formatTables(newTables)}!",
                    style = MaterialTheme.typography.titleLarge,
                    color = BihBlue,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BihYellow, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                )
            }

            Text(
                "Nagrada: $rewardMinutes minuta $rewardText 🎁",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )
            Text("📞 Pozivi i poruke uvijek rade.", style = MaterialTheme.typography.bodyMedium, color = Muted)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BigButton(
                    "POČETNA",
                    onClick = onHome,
                    modifier = Modifier.weight(1f),
                    color = Chalk,
                    textStyle = MaterialTheme.typography.titleLarge,
                )
                BigButton(
                    "PENALI ⚽",
                    onClick = onShootout,
                    modifier = Modifier.weight(1f),
                    textStyle = MaterialTheme.typography.titleLarge,
                )
            }
        }
        Confetti(Modifier.fillMaxSize())
    }
}

@Preview(showSystemUi = true)
@Composable
private fun TrophyPreview() = GolKvizTheme { TrophyScreen(setOf(3, 4), 15, "za vijesti o reprezentaciji", Player.GIRL, onHome = {}, onShootout = {}) }
